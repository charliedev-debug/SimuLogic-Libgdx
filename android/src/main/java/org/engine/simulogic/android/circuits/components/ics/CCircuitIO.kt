package org.engine.simulogic.android.circuits.components.ics

import com.badlogic.gdx.graphics.g2d.Sprite
import com.badlogic.gdx.graphics.g2d.TextureAtlas
import com.badlogic.gdx.math.Rectangle
import org.engine.simulogic.android.circuits.components.CDefaults
import org.engine.simulogic.android.circuits.components.CNode
import org.engine.simulogic.android.circuits.components.CTypes
import org.engine.simulogic.android.circuits.components.gates.CSignal
import org.engine.simulogic.android.circuits.components.lines.CLine
import org.engine.simulogic.android.circuits.theme.EnvironmentTheme
import org.engine.simulogic.android.events.CollectableEntity
import org.engine.simulogic.android.scene.LayerEnums
import org.engine.simulogic.android.scene.PlayGroundScene

class CCircuitIO(
    x: Float,
    y: Float,
    rotationDirection: Int,
    val ioDirection: Int,
    private val scene: PlayGroundScene
) : CNode() {

    private val lines = mutableListOf<CLine>()

    companion object {
        var INPUT_TOP = 0
        var INPUT_BOTTOM = 1
        var INPUT_LEFT = 2
        var INPUT_RIGHT = 3
        var OUTPUT_TOP = 4
        var OUTPUT_BOTTOM = 5
        var OUTPUT_LEFT = 6
        var OUTPUT_RIGHT = 7
    }

    constructor(x: Float, y: Float, ioDirection: Int, scene: PlayGroundScene) : this(
        x,
        y,
        ROTATE_RIGHT,
        ioDirection,
        scene
    )

    init {

        val textureAtlas =
            scene.assetManager.get("${EnvironmentTheme.name}.atlas", TextureAtlas::class.java)
        var regionTextureName = when (ioDirection) {
            INPUT_TOP -> "IC-I-TOP"
            INPUT_BOTTOM -> "IC-I-BTM"
            INPUT_RIGHT -> "IC-I-RGT"
            INPUT_LEFT -> "IC-I-LFT"
            OUTPUT_TOP -> "IC-O-TOP"
            OUTPUT_BOTTOM -> "IC-O-BTM"
            OUTPUT_RIGHT -> "IC-O-RGT"
            OUTPUT_LEFT -> "IC-O-LFT"
            else -> "IC-I-TOP"
        }
        val spriteRegion = textureAtlas.findRegion(regionTextureName)
        type = CTypes.INTEGRATED_CIRCUIT_IO
        this.rotationDirection = rotationDirection
        sprite = Sprite(spriteRegion).apply {
            setOrigin(x, y)
            setSize(CDefaults.gateWidth, CDefaults.gateHeight)
            setOriginCenter()
            when (rotationDirection) {
                ROTATE_BOTTOM -> {
                    rotation = 270f
                }

                ROTATE_TOP -> {
                    rotation = 90f
                }

                ROTATE_LEFT -> {
                    rotation = 180f
                }

                ROTATE_RIGHT -> {
                    rotation = 0f
                }
            }
            setPosition(x - CDefaults.gateWidth / 2f, y - CDefaults.gateHeight / 2f)
        }

        signals.add(CSignal(x + sprite.width * 0.8125f, y, CTypes.SIGNAL_OUT, 0, scene))
        signals.add(CSignal(x - sprite.width * 0.8125f, y, CTypes.SIGNAL_IN, 1, scene))
        signals.forEach {
            attachChild(it)
        }

        scene.getLayerById(LayerEnums.GATE_LAYER.name).also { layer ->
            layer.attachChild(this)
        }

        scene.getLayerById(LayerEnums.CONNECTION_LAYER.name).also { layer ->
            val lineWidth = 2f
            //output line segment
            getChildAt(0).getPosition()?.also { outputPosition ->
                lines.add(
                    CLine(
                        outputPosition.x,
                        outputPosition.y,
                        getPosition().x,
                        getPosition().y,
                        lineWidth
                    )
                )
            }
            //input line segments
            getChildAt(1).getPosition()?.also { outputPosition ->
                lines.add(
                    CLine(
                        outputPosition.x,
                        outputPosition.y,
                        getPosition().x,
                        outputPosition.y,
                        lineWidth
                    )
                )
            }
            lines.forEach {
                layer.attachChild(it)
            }
        }
    }

    override fun attachSelf() {
        super.attachSelf()
        scene.getLayerById(LayerEnums.CONNECTION_LAYER.name).also { layer ->
            lines.forEach {
                it.isRemoved = false
                layer.attachChild(it)
            }
        }
        scene.getLayerById(LayerEnums.GATE_LAYER.name).also { layer ->
            signals.forEach {
                it.isRemoved = false
                layer.attachChild(it)
            }
            layer.attachChild(this)
        }
    }

    override fun detachSelf() {
        super.detachSelf()
        lines.forEach { it.detachSelf() }
        signals.forEach { it.detachSelf() }
    }

    override fun execute() {
        val output = signals[0]
        val inputA = signals[1]
        output.value = inputA.value
    }

    override fun update() {
        super.update()
        if (selected) {
            updateColor(CDefaults.GATE_SELECTED_COLOR)
        } else {
            updateColor(if (signals[0].value == SIGNAL_ACTIVE) CDefaults.SIGNAL_ACTIVE_COLOR else CDefaults.GATE_UNSELECTED_COLOR)
        }
        when (rotationDirection) {
            ROTATE_RIGHT -> {
                signals[0].updatePosition(getPosition().x + sprite.width * 0.8125f, getPosition().y)
                signals[1].updatePosition(getPosition().x - sprite.width * 0.8125f, getPosition().y)
                getChildAt(0).getPosition()?.also { outputPosition ->
                    lines[0].updatePosition(
                        outputPosition.x,
                        outputPosition.y,
                        getPosition().x,
                        getPosition().y
                    )
                }
                getChildAt(1).getPosition()?.also { outputPosition ->
                    lines[1].updatePosition(
                        outputPosition.x,
                        outputPosition.y,
                        getPosition().x,
                        outputPosition.y
                    )
                }
            }

            ROTATE_LEFT -> {
                signals[0].updatePosition(getPosition().x - sprite.width * 0.8125f, getPosition().y)
                signals[1].updatePosition(getPosition().x + sprite.width * 0.8125f, getPosition().y)
                getChildAt(0).getPosition()?.also { outputPosition ->
                    lines[0].updatePosition(
                        outputPosition.x,
                        outputPosition.y,
                        getPosition().x,
                        getPosition().y
                    )
                }
                getChildAt(1).getPosition()?.also { outputPosition ->
                    lines[1].updatePosition(
                        outputPosition.x,
                        outputPosition.y,
                        getPosition().x,
                        outputPosition.y
                    )
                }
            }

            ROTATE_TOP -> {
                signals[0].updatePosition(getPosition().x, getPosition().y + sprite.width * 0.8125f)
                signals[1].updatePosition(getPosition().x, getPosition().y - sprite.width * 0.8125f)
                getChildAt(0).getPosition()?.also { outputPosition ->
                    lines[0].updatePosition(
                        outputPosition.x,
                        outputPosition.y,
                        getPosition().x,
                        getPosition().y
                    )
                }
                getChildAt(1).getPosition()?.also { outputPosition ->
                    lines[1].updatePosition(
                        outputPosition.x,
                        outputPosition.y,
                        outputPosition.x,
                        getPosition().y
                    )
                }
            }

            ROTATE_BOTTOM -> {
                signals[0].updatePosition(getPosition().x, getPosition().y - sprite.width * 0.8125f)
                signals[1].updatePosition(getPosition().x, getPosition().y + sprite.width * 0.8125f)
                getChildAt(0).getPosition()?.also { outputPosition ->
                    lines[0].updatePosition(
                        outputPosition.x,
                        outputPosition.y,
                        getPosition().x,
                        getPosition().y
                    )
                }
                getChildAt(1).getPosition()?.also { outputPosition ->
                    lines[1].updatePosition(
                        outputPosition.x,
                        outputPosition.y,
                        outputPosition.x,
                        getPosition().y
                    )
                }
            }
        }
        lines.forEach {
            it.isVisible = isVisible
        }
        data.forEach {
            it.update()
        }
    }

    override fun contains(entity: CNode): CollectableEntity? {
        val parentCollides = super.contains(entity)
        if (parentCollides != null) {
            return parentCollides
        }
        data.forEach {
            if (it is CNode) {
                val childCollides = it.contains(entity)
                if (childCollides != null) {
                    return childCollides
                }
            }
        }
        return null
    }

    override fun contains(rect: Rectangle): CollectableEntity? {
        val parentCollides = super.contains(rect)
        if (parentCollides != null) {
            return parentCollides
        }
        data.forEach {
            if (it is CNode) {
                val childCollides = it.contains(rect)
                if (childCollides != null) {
                    return childCollides
                }
            }
        }
        return null
    }

    override fun contains(x: Float, y: Float): CollectableEntity? {
        return super.contains(x, y)
    }

    override fun clone(): CNode {
        return CCircuitIO(getPosition().x, getPosition().y, rotationDirection, ioDirection, scene)
    }

}
