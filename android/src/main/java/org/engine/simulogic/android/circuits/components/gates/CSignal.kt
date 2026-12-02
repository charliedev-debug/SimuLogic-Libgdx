package org.engine.simulogic.android.circuits.components.gates

import com.badlogic.gdx.graphics.g2d.Sprite
import com.badlogic.gdx.graphics.g2d.TextureAtlas
import org.engine.simulogic.android.circuits.components.CDefaults
import org.engine.simulogic.android.circuits.components.CNode
import org.engine.simulogic.android.circuits.components.CTypes
import org.engine.simulogic.android.scene.Entity
import org.engine.simulogic.android.scene.PlayGroundScene
import org.engine.simulogic.android.circuits.theme.EnvironmentTheme

open class CSignal(x: Float, y: Float, type: CTypes, var signalIndex: Int, private val scene: PlayGroundScene) :
    CNode() {
    var parent: Entity? = null
    var child: Entity? = null
    var isLineMarkerSource = false
    init {
        val textureAtlas = scene.assetManager.get("${EnvironmentTheme.name}.atlas", TextureAtlas::class.java)
        val spriteRegion = when (type) {
            CTypes.SIGNAL_IN -> textureAtlas.findRegion("INPUT")
            CTypes.SIGNAL_OUT -> textureAtlas.findRegion("OUTPUT")
            CTypes.E_SIGNAL_IN -> textureAtlas.findRegion("E-ENABLE")
            CTypes.D_SIGNAL_IN -> textureAtlas.findRegion("D-INPUT")
            CTypes.Q_SIGNAL_OUT -> textureAtlas.findRegion("Q-OUTPUT")
            CTypes.Q_NOT_SIGNAL_OUT->textureAtlas.findRegion("Q-NOT-OUTPUT")
            CTypes.S_SIGNAL_IN -> textureAtlas.findRegion("S-INPUT")
            CTypes.R_SIGNAL_IN -> textureAtlas.findRegion("R-INPUT")
            CTypes.T_SIGNAL_IN -> textureAtlas.findRegion("T-INPUT")
            CTypes.K_SIGNAL_IN -> textureAtlas.findRegion("K-INPUT")
            CTypes.J_SIGNAL_IN -> textureAtlas.findRegion("J-INPUT")
            CTypes.C_SIGNAL_OUT->textureAtlas.findRegion("C-OUTPUT")
            CTypes.S_SIGNAL_OUT->textureAtlas.findRegion("S-OUTPUT")
            CTypes.CLK_SIGNAL_IN ->textureAtlas.findRegion("CLK-INPUT")
            CTypes.SIGNAL_RANGE_POINT->textureAtlas.findRegion("MOVE-INPUT")
            else -> textureAtlas.findRegion("INPUT")
        }
        sprite = Sprite(spriteRegion).apply {
            setOrigin(x, y)
            setSize(CDefaults.signalIconRadius, CDefaults.signalIconRadius)
            setOriginCenter()
            setPosition(x - CDefaults.signalIconRadius / 2f, y - CDefaults.signalIconRadius / 2f)
            rotation = 0f
        }
        this.type = type
    }

    override fun setSize(width: Float, height: Float) {
        sprite.apply {
            setOrigin(getPosition().x, getPosition().y)
            setSize(width, height)
            setOriginCenter()
            setPosition(getPosition().x - width/ 2f, getPosition().y - height / 2f)
            rotation = 0f
        }
    }

    override fun setHeight(value: Float) {
        setSize(sprite.width,value)
    }

    override fun setWidth(value: Float) {
       setSize(value, sprite.height)
    }

    override fun update() {
        super.update()
        if(selected){
            updateColor(CDefaults.INPUT_SELECTED_COLOR)
        }else{
            updateColor(if(value == SIGNAL_ACTIVE) CDefaults.SIGNAL_ACTIVE_COLOR else  CDefaults.INPUT_UNSELECTED_COLOR)
        }
    }

    override fun clone(): CSignal {
        return CSignal(getPosition().x, getPosition().y, type, signalIndex, scene)
    }
}
