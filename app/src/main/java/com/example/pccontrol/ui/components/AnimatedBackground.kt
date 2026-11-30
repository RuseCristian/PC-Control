package com.example.pccontrol.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import com.example.pccontrol.model.AnimatedBackgroundStyle
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

private const val PI_F = 3.1415927f
private const val TWO_PI_F = 6.2831855f

// PCB State Models (CIRCUIT_BOARD_HUD)
private class PcbPoint(val x: Float, val y: Float)

private class PcbTrace(
    val points: List<PcbPoint>,
    val strokeWidth: Float
)

private class PcbVia(val x: Float, val y: Float, val radius: Float)

private class PcbSignal(
    val traceIndex: Int,
    var progress: Float,
    val speed: Float
)

// Interstellar Evasion State Models (SYNTHWAVE_GRID_HORIZON)
private class ThrustParticle(
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val maxLife: Float,
    var age: Float = 0f
)

private class GeometricAsteroid(
    var xRatio: Float,
    var yRatio: Float,
    val radiusPx: Float,
    val speedRatio: Float,
    val rotSpeed: Float,
    var currentRot: Float,
    val vertexOffsets: List<Offset>
)

// Vertex State Model (CYBER_WARP_STREAM)
private class Vertex3D(val x: Float, val y: Float, val z: Float)

// Ripple Pond State Model (RIPPLE_POND). Positions/radius are ratios so no canvas size is needed in update.
private class Ripple(
    val x: Float,
    val y: Float,
    val maxRadiusRatio: Float,
    val maxAge: Float,
    var age: Float = 0f
)

private fun newRipple(randomAge: Boolean = false): Ripple {
    val maxAge = 3.4f + Random.nextFloat() * 2.2f
    return Ripple(
        x = Random.nextFloat() * 0.9f + 0.05f,
        y = Random.nextFloat() * 0.9f + 0.05f,
        maxRadiusRatio = 0.35f + Random.nextFloat() * 0.35f,
        maxAge = maxAge,
        age = if (randomAge) Random.nextFloat() * maxAge * 0.6f else 0f
    )
}

// Particle Flow Field State Model (PARTICLE_FLOW_FIELD)
private const val FLOW_TRAIL = 14

private class FlowParticle {
    var x = 0f
    var y = 0f
    var age = 0f
    var life = 1f
    var speed = 0.1f
    val tx = FloatArray(FLOW_TRAIL)
    val ty = FloatArray(FLOW_TRAIL)

    init {
        respawn(randomAge = true)
    }

    fun respawn(randomAge: Boolean = false) {
        x = Random.nextFloat()
        y = Random.nextFloat()
        life = 4f + Random.nextFloat() * 5f
        age = if (randomAge) Random.nextFloat() * life else 0f
        speed = 0.14f + Random.nextFloat() * 0.12f
        for (k in 0 until FLOW_TRAIL) {
            tx[k] = x
            ty[k] = y
        }
    }
}

private fun flowAngle(x: Float, y: Float, t: Float): Float {
    val a = sin(x * 5.2f + t * 0.25f) +
            cos(y * 4.6f - t * 0.19f) +
            sin((x + y) * 3.1f + t * 0.13f)
    return a * 1.05f
}

// Constellation State Models (CONSTELLATION_NETWORK)
private class ConstellationNode(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val radius: Float
)

private class ConstellationPulse(
    var from: Int,
    var to: Int,
    var progress: Float,
    val speed: Float
)

private fun pickNeighbor(
    nodes: List<ConstellationNode>,
    from: Int,
    w: Float,
    h: Float,
    linkDist: Float
): Int {
    val src = nodes[from]
    val l2 = linkDist * linkDist
    val candidates = ArrayList<Int>()
    var nearest = from
    var nearestD2 = Float.MAX_VALUE
    for (j in nodes.indices) {
        if (j == from) continue
        val dx = (nodes[j].x - src.x) * w
        val dy = (nodes[j].y - src.y) * h
        val d2 = dx * dx + dy * dy
        if (d2 < l2) candidates.add(j)
        if (d2 < nearestD2) {
            nearestD2 = d2
            nearest = j
        }
    }
    return if (candidates.isNotEmpty()) candidates[Random.nextInt(candidates.size)] else nearest
}

/**
 * Draws a soft radial glow with a gaussian-style falloff that reaches exactly 0 alpha
 * at the radius, so there is no visible hard edge.
 */
private fun DrawScope.drawSoftGlow(
    color: Color,
    center: Offset,
    radius: Float,
    peakAlpha: Float
) {
    val steps = 14
    val stops = Array(steps + 1) { i ->
        val t = i / steps.toFloat()
        val falloff = if (i == steps) 0f else exp(-4.5f * t * t)
        t to color.copy(alpha = peakAlpha * falloff)
    }

    drawRect(
        brush = Brush.radialGradient(
            *stops,
            center = center,
            radius = radius
        ),
        topLeft = Offset(center.x - radius, center.y - radius),
        size = Size(radius * 2f, radius * 2f)
    )
}

@Composable
fun AnimatedBackground(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: AnimatedBackgroundStyle = AnimatedBackgroundStyle.CYBER_WARP_STREAM,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val bgColor = MaterialTheme.colorScheme.background

    // Frame-tick state to drive ~25 FPS relaxed invalidation (~40ms per frame)
    var frameTimeNanos by remember { mutableLongStateOf(0L) }
    var accumulatedTimeSec by remember { mutableFloatStateOf(0f) }

    // Last known canvas size (plain array, not state) so update logic can do pixel-space math
    val canvasSize = remember { floatArrayOf(1f, 1f) }

    // State for Interstellar Evasion
    val thrustParticles = remember { mutableStateListOf<ThrustParticle>() }
    val asteroids = remember { mutableStateListOf<GeometricAsteroid>() }
    var currentShipY by remember { mutableFloatStateOf(0f) }
    var lastShipY by remember { mutableFloatStateOf(0f) }

    // State collections for Tech Circuit PCB
    val pcbTraces = remember { mutableStateListOf<PcbTrace>() }
    val pcbVias = remember { mutableStateListOf<PcbVia>() }
    val pcbSignals = remember { mutableStateListOf<PcbSignal>() }

    // State for Ripple Pond, Flow Field, Constellation
    val ripples = remember { mutableStateListOf<Ripple>() }
    val flowParticles = remember { mutableStateListOf<FlowParticle>() }
    val nodes = remember { mutableStateListOf<ConstellationNode>() }
    val pulses = remember { mutableStateListOf<ConstellationPulse>() }

    if (enabled) {
        LaunchedEffect(enabled, style) {
            thrustParticles.clear()
            asteroids.clear()
            currentShipY = 0f
            lastShipY = 0f
            pcbTraces.clear()
            pcbVias.clear()
            pcbSignals.clear()
            ripples.clear()
            flowParticles.clear()
            nodes.clear()
            pulses.clear()

            // Style-specific initial state
            when (style) {
                AnimatedBackgroundStyle.RIPPLE_POND -> {
                    repeat(3) { ripples.add(newRipple(randomAge = true)) }
                }
                AnimatedBackgroundStyle.PARTICLE_FLOW_FIELD -> {
                    repeat(170) { flowParticles.add(FlowParticle()) }
                }
                AnimatedBackgroundStyle.CONSTELLATION_NETWORK -> {
                    repeat(55) {
                        nodes.add(
                            ConstellationNode(
                                x = Random.nextFloat(),
                                y = Random.nextFloat(),
                                vx = (Random.nextFloat() - 0.5f) * 0.05f,
                                vy = (Random.nextFloat() - 0.5f) * 0.05f,
                                radius = 2f + Random.nextFloat() * 2.2f
                            )
                        )
                    }
                    repeat(10) {
                        val from = Random.nextInt(nodes.size)
                        pulses.add(
                            ConstellationPulse(
                                from = from,
                                to = Random.nextInt(nodes.size),
                                progress = Random.nextFloat(),
                                speed = 0.5f + Random.nextFloat() * 0.5f
                            )
                        )
                    }
                }
                else -> {}
            }

            var lastRenderNanos = 0L
            // Target ~25 FPS for smooth, relaxed, battery-friendly ambient motion (~40ms per frame)
            val frameIntervalNanos = 40_000_000L

            while (true) {
                withFrameNanos { frameNanos ->
                    if (lastRenderNanos == 0L) lastRenderNanos = frameNanos

                    if (frameNanos - lastRenderNanos >= frameIntervalNanos) {
                        val dt = ((frameNanos - lastRenderNanos) / 1_000_000_000f).coerceIn(0.01f, 0.1f)
                        lastRenderNanos = frameNanos
                        accumulatedTimeSec += dt

                        when (style) {
                            AnimatedBackgroundStyle.SYNTHWAVE_GRID_HORIZON -> {
                                // Update Thrust Particles
                                val iterator = thrustParticles.iterator()
                                while (iterator.hasNext()) {
                                    val particle = iterator.next()
                                    particle.age += dt
                                    particle.x += particle.vx * dt
                                    particle.y += particle.vy * dt
                                    if (particle.age >= particle.maxLife) {
                                        iterator.remove()
                                    }
                                }

                                // Update Asteroids
                                asteroids.forEach { asteroid ->
                                    asteroid.xRatio -= asteroid.speedRatio * dt
                                    asteroid.currentRot += asteroid.rotSpeed * dt
                                    if (asteroid.xRatio < -0.15f) {
                                        asteroid.xRatio = 1.18f
                                        asteroid.yRatio = Random.nextFloat() * 0.85f + 0.08f
                                    }
                                }
                            }
                            AnimatedBackgroundStyle.CIRCUIT_BOARD_HUD -> {
                                pcbSignals.forEach { signal ->
                                    signal.progress += signal.speed * dt
                                    if (signal.progress >= 1f) {
                                        signal.progress = 0f
                                    }
                                }
                            }
                            AnimatedBackgroundStyle.RIPPLE_POND -> {
                                val it = ripples.iterator()
                                while (it.hasNext()) {
                                    val r = it.next()
                                    r.age += dt
                                    if (r.age >= r.maxAge) it.remove()
                                }
                                if (ripples.size < 12 && Random.nextFloat() < dt * 1.2f) {
                                    ripples.add(newRipple())
                                }
                            }
                            AnimatedBackgroundStyle.PARTICLE_FLOW_FIELD -> {
                                val t = accumulatedTimeSec
                                flowParticles.forEach { p ->
                                    p.age += dt
                                    if (p.age >= p.life || p.x < 0f || p.x > 1f || p.y < 0f || p.y > 1f) {
                                        p.respawn()
                                    } else {
                                        val a = flowAngle(p.x, p.y, t)
                                        p.x += cos(a) * p.speed * dt
                                        p.y += sin(a) * p.speed * dt
                                        for (k in FLOW_TRAIL - 1 downTo 1) {
                                            p.tx[k] = p.tx[k - 1]
                                            p.ty[k] = p.ty[k - 1]
                                        }
                                        p.tx[0] = p.x
                                        p.ty[0] = p.y
                                    }
                                }
                            }
                            AnimatedBackgroundStyle.CONSTELLATION_NETWORK -> {
                                nodes.forEach { n ->
                                    n.x += n.vx * dt
                                    n.y += n.vy * dt
                                    if (n.x < 0f) { n.x = 0f; n.vx = abs(n.vx) }
                                    else if (n.x > 1f) { n.x = 1f; n.vx = -abs(n.vx) }
                                    if (n.y < 0f) { n.y = 0f; n.vy = abs(n.vy) }
                                    else if (n.y > 1f) { n.y = 1f; n.vy = -abs(n.vy) }
                                }
                                val w = canvasSize[0]
                                val h = canvasSize[1]
                                val linkDist = min(w, h) * 0.30f
                                pulses.forEach { p ->
                                    p.progress += p.speed * dt
                                    if (p.progress >= 1f) {
                                        p.progress = 0f
                                        val next = pickNeighbor(nodes, p.to, w, h, linkDist)
                                        p.from = p.to
                                        p.to = next
                                    }
                                }
                            }
                            else -> {
                                // Time-driven continuous render calculations
                            }
                        }

                        // Trigger Compose Canvas invalidation at relaxed ~25 FPS
                        frameTimeNanos = frameNanos
                    }
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        if (enabled) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Reading frameTimeNanos registers dependency for ~25 FPS Canvas invalidation
                frameTimeNanos

                val width = size.width
                val height = size.height
                val time = accumulatedTimeSec
                canvasSize[0] = width
                canvasSize[1] = height

                if (width > 0 && height > 0) {
                    when (style) {
                        AnimatedBackgroundStyle.CYBER_WARP_STREAM -> {
                            // -------------------------------------------------------------
                            // STYLE 1: Spinning Tesseract (4D Hypercube Wireframe)
                            // -------------------------------------------------------------
                            val center = Offset(width * 0.5f, height * 0.44f)

                            // 1. Ambient Background Light Bloom (soft, no hard edge)
                            drawSoftGlow(
                                color = accentColor,
                                center = center,
                                radius = width * 0.70f,
                                peakAlpha = if (isDark) 0.28f else 0.14f
                            )

                            val rotX = time * 0.35f
                            val rotY = time * 0.55f
                            val rotZ = time * 0.22f

                            // Compact, refined tesseract scale
                            val outerSize = min(width, height) * 0.16f
                            val innerSize = outerSize * 0.52f

                            val unitVertices = listOf(
                                Vertex3D(-1f, -1f, -1f), Vertex3D(1f, -1f, -1f),
                                Vertex3D(1f, 1f, -1f), Vertex3D(-1f, 1f, -1f),
                                Vertex3D(-1f, -1f, 1f), Vertex3D(1f, -1f, 1f),
                                Vertex3D(1f, 1f, 1f), Vertex3D(-1f, 1f, 1f)
                            )

                            val cubeEdges = listOf(
                                Pair(0, 1), Pair(1, 2), Pair(2, 3), Pair(3, 0),
                                Pair(4, 5), Pair(5, 6), Pair(6, 7), Pair(7, 4),
                                Pair(0, 4), Pair(1, 5), Pair(2, 6), Pair(3, 7)
                            )

                            val fov = 480f
                            val zDist = 520f

                            fun projectVertex(v: Vertex3D, scale: Float): Offset {
                                val sx = v.x * scale
                                val sy = v.y * scale
                                val sz = v.z * scale

                                // Rotate Y
                                val x1 = sx * cos(rotY) + sz * sin(rotY)
                                val y1 = sy
                                val z1 = -sx * sin(rotY) + sz * cos(rotY)

                                // Rotate X
                                val x2 = x1
                                val y2 = y1 * cos(rotX) - z1 * sin(rotX)
                                val z2 = y1 * sin(rotX) + z1 * cos(rotX)

                                // Rotate Z
                                val x3 = x2 * cos(rotZ) - y2 * sin(rotZ)
                                val y3 = x2 * sin(rotZ) + y2 * cos(rotZ)
                                val z3 = z2

                                val px = center.x + (x3 * fov) / (z3 + zDist)
                                val py = center.y + (y3 * fov) / (z3 + zDist)
                                return Offset(px, py)
                            }

                            val outerProjected = unitVertices.map { projectVertex(it, outerSize) }
                            val innerProjected = unitVertices.map { projectVertex(it, innerSize) }

                            // Draw Interconnecting Tesseract Hypercube Ribs (outer to inner)
                            for (vIdx in 0..7) {
                                val p1 = outerProjected[vIdx]
                                val p2 = innerProjected[vIdx]
                                drawLine(
                                    color = accentColor.copy(alpha = if (isDark) 0.35f else 0.18f),
                                    start = p1,
                                    end = p2,
                                    strokeWidth = 1.8f,
                                    cap = StrokeCap.Round
                                )
                            }

                            // Draw Inner Cube Wireframe
                            cubeEdges.forEach { (v1, v2) ->
                                drawLine(
                                    color = accentColor.copy(alpha = if (isDark) 0.60f else 0.32f),
                                    start = innerProjected[v1],
                                    end = innerProjected[v2],
                                    strokeWidth = 2.2f,
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = Color.White.copy(alpha = 0.85f),
                                    start = innerProjected[v1],
                                    end = innerProjected[v2],
                                    strokeWidth = 1.0f,
                                    cap = StrokeCap.Round
                                )
                            }

                            // Draw Outer Cube Wireframe
                            cubeEdges.forEach { (v1, v2) ->
                                drawLine(
                                    color = accentColor.copy(alpha = if (isDark) 0.50f else 0.28f),
                                    start = outerProjected[v1],
                                    end = outerProjected[v2],
                                    strokeWidth = 3.8f,
                                    cap = StrokeCap.Round
                                )
                                drawLine(
                                    color = Color.White.copy(alpha = 0.90f),
                                    start = outerProjected[v1],
                                    end = outerProjected[v2],
                                    strokeWidth = 1.4f,
                                    cap = StrokeCap.Round
                                )
                            }

                            // Draw Glowing Tesseract Vertex Corner Nodes
                            outerProjected.forEach { pt ->
                                drawCircle(
                                    color = accentColor.copy(alpha = 0.65f),
                                    radius = 5.2f,
                                    center = pt
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = 2.4f,
                                    center = pt
                                )
                            }
                        }

                        AnimatedBackgroundStyle.SYNTHWAVE_GRID_HORIZON -> {
                            // -------------------------------------------------------------
                            // STYLE 2: Interstellar Evasion (Active AI Dodging)
                            // -------------------------------------------------------------
                            if (asteroids.isEmpty()) {
                                repeat(14) {
                                    val numVerts = Random.nextInt(5, 8)
                                    val radius = Random.nextFloat() * 22f + 16f
                                    val verts = mutableListOf<Offset>()
                                    for (v in 0 until numVerts) {
                                        val angle = (v.toFloat() / numVerts) * 6.28318f
                                        val rMod = radius * (0.75f + Random.nextFloat() * 0.5f)
                                        verts.add(Offset(cos(angle) * rMod, sin(angle) * rMod))
                                    }

                                    asteroids.add(
                                        GeometricAsteroid(
                                            xRatio = Random.nextFloat() * 1.2f,
                                            yRatio = Random.nextFloat() * 0.82f + 0.09f,
                                            radiusPx = radius,
                                            speedRatio = 0.12f + Random.nextFloat() * 0.22f,
                                            rotSpeed = (Random.nextFloat() - 0.5f) * 1.8f,
                                            currentRot = Random.nextFloat() * 6.28f,
                                            vertexOffsets = verts
                                        )
                                    )
                                }
                            }

                            val shipX = width * 0.26f
                            val baseShipY = height * 0.50f + sin(time * 0.7f) * (height * 0.12f)

                            if (currentShipY == 0f) {
                                currentShipY = baseShipY
                                lastShipY = baseShipY
                            }

                            // 1. Predictive Trajectory AI: Look ahead at ALL incoming asteroids across flight corridor
                            val minY = height * 0.12f
                            val maxY = height * 0.88f
                            val lookaheadPx = width * 0.75f
                            val shipSafetyRadius = 45f

                            val activeThreats = asteroids.filter { asteroid ->
                                val astX = asteroid.xRatio * width
                                astX >= shipX - 40f && astX <= shipX + lookaheadPx
                            }

                            val sampleSteps = 30
                            var bestY = baseShipY
                            var minCost = Float.MAX_VALUE

                            for (step in 0..sampleSteps) {
                                val candY = minY + (maxY - minY) * (step.toFloat() / sampleSteps)
                                var cost = abs(candY - baseShipY) * 0.15f

                                activeThreats.forEach { threat ->
                                    val astX = threat.xRatio * width
                                    val astY = threat.yRatio * height
                                    val safeDist = threat.radiusPx + shipSafetyRadius
                                    val distX = astX - shipX
                                    val distY = abs(candY - astY)

                                    val urgency = (1f - (distX / lookaheadPx).coerceIn(0f, 1f))

                                    if (distY < safeDist) {
                                        val penetration = safeDist - distY
                                        cost += (penetration / safeDist) * 10000f * (1f + urgency * 3f)
                                    } else {
                                        val margin = distY - safeDist
                                        if (margin < 30f) {
                                            cost += (1f - margin / 30f) * 150f * (1f + urgency)
                                        }
                                    }
                                }

                                cost += abs(candY - currentShipY) * 0.2f

                                if (cost < minCost) {
                                    minCost = cost
                                    bestY = candY
                                }
                            }

                            // Smoothly interpolate current position toward optimal clearance trajectory
                            lastShipY = currentShipY
                            val dyTarget = bestY - currentShipY
                            currentShipY += dyTarget * 0.06f

                            val shipY = currentShipY
                            val dy = shipY - lastShipY
                            val pitchAngleRad = atan2(dy * 0.14f, 1f)

                            // 2. Emit Thrust Particles from Engine
                            val engineOffset = Offset(-26f, 0f)
                            val engineX = shipX + engineOffset.x * cos(pitchAngleRad) - engineOffset.y * sin(pitchAngleRad)
                            val engineY = shipY + engineOffset.x * sin(pitchAngleRad) + engineOffset.y * cos(pitchAngleRad)

                            if (Random.nextFloat() < 0.85f) {
                                thrustParticles.add(
                                    ThrustParticle(
                                        x = engineX,
                                        y = engineY,
                                        vx = -140f - Random.nextFloat() * 120f,
                                        vy = (Random.nextFloat() - 0.5f) * 45f,
                                        size = 2.2f + Random.nextFloat() * 3.5f,
                                        maxLife = 0.45f + Random.nextFloat() * 0.35f
                                    )
                                )
                            }

                            // 3. Render Particle Thrust Stream
                            thrustParticles.forEach { p ->
                                val lifeP = (p.age / p.maxLife).coerceIn(0f, 1f)
                                val alpha = (1f - lifeP) * (if (isDark) 0.85f else 0.5f)

                                // Soft halo instead of a hard-edged circle
                                drawSoftGlow(
                                    color = accentColor,
                                    center = Offset(p.x, p.y),
                                    radius = p.size * (1f + lifeP * 1.8f) * 2.2f,
                                    peakAlpha = alpha * 0.6f
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = alpha),
                                    radius = p.size * 0.6f,
                                    center = Offset(p.x, p.y)
                                )
                            }

                            // 4. Render Geometric Asteroids in Accent Theme Color
                            asteroids.forEach { asteroid ->
                                val astX = asteroid.xRatio * width
                                val astY = asteroid.yRatio * height

                                val astPath = Path()
                                asteroid.vertexOffsets.forEachIndexed { idx, v ->
                                    val rx = v.x * cos(asteroid.currentRot) - v.y * sin(asteroid.currentRot)
                                    val ry = v.x * sin(asteroid.currentRot) + v.y * cos(asteroid.currentRot)
                                    val px = astX + rx
                                    val py = astY + ry
                                    if (idx == 0) astPath.moveTo(px, py) else astPath.lineTo(px, py)
                                }
                                astPath.close()

                                // Asteroid Body Fill in Accent Color
                                drawPath(
                                    path = astPath,
                                    color = accentColor.copy(alpha = if (isDark) 0.18f else 0.10f)
                                )
                                // Asteroid Glowing Wireframe Border
                                drawPath(
                                    path = astPath,
                                    color = accentColor.copy(alpha = if (isDark) 0.85f else 0.60f),
                                    style = Stroke(width = 2.4f, cap = StrokeCap.Round)
                                )
                                drawPath(
                                    path = astPath,
                                    color = Color.White.copy(alpha = 0.80f),
                                    style = Stroke(width = 1.1f, cap = StrokeCap.Round)
                                )
                            }

                            // 5. Render Stylized Rocketship Profile in Accent Theme Color
                            val shipPath = Path().apply {
                                val cosA = cos(pitchAngleRad)
                                val sinA = sin(pitchAngleRad)

                                fun transform(x: Float, y: Float): Offset {
                                    return Offset(
                                        shipX + x * cosA - y * sinA,
                                        shipY + x * sinA + y * cosA
                                    )
                                }

                                val nose = transform(28f, 0f)
                                val topWing = transform(-12f, -16f)
                                val rearTop = transform(-24f, -6f)
                                val engine = transform(-26f, 0f)
                                val rearBottom = transform(-24f, 6f)
                                val bottomWing = transform(-12f, 16f)

                                moveTo(nose.x, nose.y)
                                lineTo(topWing.x, topWing.y)
                                lineTo(rearTop.x, rearTop.y)
                                lineTo(engine.x, engine.y)
                                lineTo(rearBottom.x, rearBottom.y)
                                lineTo(bottomWing.x, bottomWing.y)
                                close()
                            }

                            // Rocket Body Fill & Glowing Accent Border
                            drawPath(
                                path = shipPath,
                                color = accentColor.copy(alpha = if (isDark) 0.35f else 0.20f)
                            )
                            drawPath(
                                path = shipPath,
                                color = accentColor,
                                style = Stroke(width = 3.0f, cap = StrokeCap.Round)
                            )
                            drawPath(
                                path = shipPath,
                                color = Color.White,
                                style = Stroke(width = 1.3f, cap = StrokeCap.Round)
                            )
                        }

                        AnimatedBackgroundStyle.CIRCUIT_BOARD_HUD -> {
                            // -------------------------------------------------------------
                            // STYLE 4: Tech Circuit PCB
                            // -------------------------------------------------------------
                            if (pcbTraces.isEmpty()) {
                                repeat(10) { t ->
                                    val points = mutableListOf<PcbPoint>()
                                    var currX = Random.nextFloat() * width
                                    var currY = (0.1f + t * 0.08f) * height
                                    points.add(PcbPoint(currX, currY))

                                    repeat(5) {
                                        val angleStep = Random.nextInt(0, 4) * 45f * (3.14159f / 180f)
                                        val len = Random.nextFloat() * 140f + 80f
                                        currX += cos(angleStep) * len
                                        currY += sin(angleStep) * len
                                        points.add(PcbPoint(currX, currY))
                                        pcbVias.add(PcbVia(currX, currY, 4.5f))
                                    }

                                    pcbTraces.add(PcbTrace(points, strokeWidth = 2.2f))
                                    pcbSignals.add(
                                        PcbSignal(
                                            traceIndex = t,
                                            progress = Random.nextFloat(),
                                            speed = Random.nextFloat() * 0.3f + 0.15f
                                        )
                                    )
                                }
                            }

                            // Ambient background halo glow (soft, no hard edge)
                            drawSoftGlow(
                                color = accentColor,
                                center = Offset(width * 0.5f, height * 0.5f),
                                radius = width * 0.95f,
                                peakAlpha = if (isDark) 0.16f else 0.08f
                            )

                            // PCB Copper Traces with soft glow line
                            pcbTraces.forEach { trace ->
                                val path = Path()
                                trace.points.forEachIndexed { i, pt ->
                                    if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                                }

                                drawPath(
                                    path = path,
                                    color = accentColor.copy(alpha = 0.15f),
                                    style = Stroke(width = trace.strokeWidth * 3.0f, cap = StrokeCap.Round)
                                )
                                drawPath(
                                    path = path,
                                    color = accentColor.copy(alpha = 0.35f),
                                    style = Stroke(width = trace.strokeWidth, cap = StrokeCap.Round)
                                )
                            }

                            // Circular Via Pads
                            pcbVias.forEach { via ->
                                drawSoftGlow(
                                    color = accentColor,
                                    center = Offset(via.x, via.y),
                                    radius = via.radius * 4.5f,
                                    peakAlpha = 0.35f
                                )
                                drawCircle(
                                    color = accentColor.copy(alpha = 0.6f),
                                    radius = via.radius,
                                    center = Offset(via.x, via.y),
                                    style = Stroke(width = 1.5f)
                                )
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.85f),
                                    radius = via.radius * 0.4f,
                                    center = Offset(via.x, via.y)
                                )
                            }

                            // Flowing PCB Signals
                            pcbSignals.forEach { signal ->
                                val trace = pcbTraces[signal.traceIndex % pcbTraces.size]
                                if (trace.points.size >= 2) {
                                    val totalSegs = trace.points.size - 1
                                    val segProgress = signal.progress * totalSegs
                                    val segIdx = segProgress.toInt().coerceIn(0, totalSegs - 1)
                                    val localP = segProgress - segIdx

                                    val p1 = trace.points[segIdx]
                                    val p2 = trace.points[segIdx + 1]
                                    val sx = p1.x + (p2.x - p1.x) * localP
                                    val sy = p1.y + (p2.y - p1.y) * localP

                                    drawSoftGlow(
                                        color = accentColor,
                                        center = Offset(sx, sy),
                                        radius = 24f,
                                        peakAlpha = 0.55f
                                    )
                                    drawCircle(
                                        color = accentColor.copy(alpha = 0.85f),
                                        radius = 6.5f,
                                        center = Offset(sx, sy)
                                    )
                                    drawCircle(
                                        color = Color.White,
                                        radius = 3.2f,
                                        center = Offset(sx, sy)
                                    )
                                }
                            }
                        }

                        AnimatedBackgroundStyle.RIPPLE_POND -> {
                            // -------------------------------------------------------------
                            // STYLE 5: Ripple Pond
                            // Expanding concentric rings that overlap and interfere
                            // -------------------------------------------------------------
                            drawSoftGlow(
                                color = accentColor,
                                center = Offset(width * 0.5f, height * 0.5f),
                                radius = max(width, height) * 0.7f,
                                peakAlpha = if (isDark) 0.08f else 0.04f
                            )

                            val minDim = min(width, height)
                            ripples.forEach { r ->
                                val p = (r.age / r.maxAge).coerceIn(0f, 1f)
                                val ease = 1f - (1f - p) * (1f - p) * (1f - p)
                                val radius = r.maxRadiusRatio * minDim * ease
                                val fade = 1f - p
                                val a = fade * fade * (if (isDark) 0.75f else 0.55f)
                                val c = Offset(r.x * width, r.y * height)

                                if (radius > 1f) {
                                    // Stacked strokes fake a soft-edged wide ring
                                    drawCircle(accentColor.copy(alpha = a * 0.06f), radius, c, style = Stroke(width = 22f))
                                    drawCircle(accentColor.copy(alpha = a * 0.10f), radius, c, style = Stroke(width = 12f))
                                    drawCircle(accentColor.copy(alpha = a * 0.18f), radius, c, style = Stroke(width = 6f))
                                    // Crisp lead ring
                                    drawCircle(accentColor.copy(alpha = a), radius, c, style = Stroke(width = 2.2f))
                                    drawCircle(Color.White.copy(alpha = a * 0.8f), radius, c, style = Stroke(width = 1.0f))
                                    // Trailing rings
                                    drawCircle(accentColor.copy(alpha = a * 0.55f), radius * 0.78f, c, style = Stroke(width = 1.6f))
                                    drawCircle(accentColor.copy(alpha = a * 0.30f), radius * 0.58f, c, style = Stroke(width = 1.2f))
                                }

                                // Impact flash at the origin
                                if (p < 0.25f) {
                                    val k = 1f - p / 0.25f
                                    drawSoftGlow(accentColor, c, 46f + p * 120f, k * 0.55f)
                                    drawCircle(Color.White.copy(alpha = k * 0.9f), 3f, c)
                                }
                            }
                        }

                        AnimatedBackgroundStyle.PARTICLE_FLOW_FIELD -> {
                            // -------------------------------------------------------------
                            // STYLE 6: Particle Flow Field
                            // Particles with fading trails following a slowly evolving field
                            // -------------------------------------------------------------
                            drawSoftGlow(
                                color = accentColor,
                                center = Offset(width * 0.5f, height * 0.5f),
                                radius = max(width, height) * 0.7f,
                                peakAlpha = if (isDark) 0.10f else 0.05f
                            )

                            val peak = if (isDark) 0.75f else 0.55f
                            flowParticles.forEach { p ->
                                val env = sin(PI_F * (p.age / p.life).coerceIn(0f, 1f))
                                if (env > 0.01f) {
                                    for (k in 0 until FLOW_TRAIL - 1) {
                                        val f = 1f - k / (FLOW_TRAIL - 1f)
                                        drawLine(
                                            color = accentColor.copy(alpha = env * f * peak),
                                            start = Offset(p.tx[k] * width, p.ty[k] * height),
                                            end = Offset(p.tx[k + 1] * width, p.ty[k + 1] * height),
                                            strokeWidth = 1.2f + 1.6f * f,
                                            cap = StrokeCap.Round
                                        )
                                    }
                                    drawCircle(
                                        color = Color.White.copy(alpha = env * 0.9f),
                                        radius = 1.8f,
                                        center = Offset(p.tx[0] * width, p.ty[0] * height)
                                    )
                                }
                            }
                        }

                        AnimatedBackgroundStyle.CONSTELLATION_NETWORK -> {
                            // -------------------------------------------------------------
                            // STYLE 7: Constellation Network
                            // Drifting nodes link up when close; pulses hop along the links
                            // -------------------------------------------------------------
                            drawSoftGlow(
                                color = accentColor,
                                center = Offset(width * 0.5f, height * 0.5f),
                                radius = max(width, height) * 0.75f,
                                peakAlpha = if (isDark) 0.10f else 0.05f
                            )

                            val linkDist = min(width, height) * 0.30f
                            val l2 = linkDist * linkDist
                            val lineMax = if (isDark) 0.55f else 0.40f

                            for (i in nodes.indices) {
                                val a = nodes[i]
                                for (j in i + 1 until nodes.size) {
                                    val b = nodes[j]
                                    val dx = (a.x - b.x) * width
                                    val dy = (a.y - b.y) * height
                                    val d2 = dx * dx + dy * dy
                                    if (d2 < l2) {
                                        val k = 1f - sqrt(d2) / linkDist
                                        drawLine(
                                            color = accentColor.copy(alpha = k * lineMax),
                                            start = Offset(a.x * width, a.y * height),
                                            end = Offset(b.x * width, b.y * height),
                                            strokeWidth = 1.0f + k * 1.2f,
                                            cap = StrokeCap.Round
                                        )
                                    }
                                }
                            }

                            nodes.forEach { n ->
                                val c = Offset(n.x * width, n.y * height)
                                drawSoftGlow(accentColor, c, n.radius * 7f, 0.40f)
                                drawCircle(accentColor.copy(alpha = 0.85f), n.radius, c)
                                drawCircle(Color.White.copy(alpha = 0.9f), n.radius * 0.45f, c)
                            }

                            pulses.forEach { p ->
                                val a = nodes[p.from]
                                val b = nodes[p.to]
                                val dx = (a.x - b.x) * width
                                val dy = (a.y - b.y) * height
                                if (dx * dx + dy * dy < l2) {
                                    val px = (a.x + (b.x - a.x) * p.progress) * width
                                    val py = (a.y + (b.y - a.y) * p.progress) * height
                                    val c = Offset(px, py)
                                    drawSoftGlow(accentColor, c, 20f, 0.6f)
                                    drawCircle(Color.White, 2.6f, c)
                                }
                            }
                        }
                    }
                }
            }
        }

        content()
    }
}