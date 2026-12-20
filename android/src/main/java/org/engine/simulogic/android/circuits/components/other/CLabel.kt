package org.engine.simulogic.android.circuits.components.other

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.GlyphLayout
import com.badlogic.gdx.graphics.g2d.Sprite
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.graphics.g2d.TextureAtlas
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector2
import org.engine.simulogic.android.circuits.components.CDefaults
import org.engine.simulogic.android.circuits.components.CNode
import org.engine.simulogic.android.circuits.components.CTypes
import org.engine.simulogic.android.circuits.theme.EnvironmentTheme
import org.engine.simulogic.android.events.CollectableEntity
import org.engine.simulogic.android.scene.Entity
import org.engine.simulogic.android.scene.LayerEnums
import org.engine.simulogic.android.scene.PlayGroundScene

open class CLabel(private val font:BitmapFont, var fontSize:Float, var text:String, x:Float, y:Float, private val scene: PlayGroundScene, private  val layerId: LayerEnums = LayerEnums.GRID_LAYER_LABELS):CNode() {
    private val position = Vector2(x,y)
    private val layout = GlyphLayout()
    var anchor: CAnchor? = null
    var color = Color.WHITE
    init {
        val textureAtlas = scene.assetManager.get("${EnvironmentTheme.name}.atlas", TextureAtlas::class.java)
        val spriteRegion = textureAtlas.findRegion("TRANSPARENT")
        type = CTypes.LABEL
        sprite = Sprite(spriteRegion)
        scene.getLayerById(layerId.name).also {  layer->
            layer.attachChild(this)
        }
    }

    override fun draw(spriteBatch: SpriteBatch) {
     if(text.isNotEmpty()) {
        font.color = color
        font.data.setScale(fontSize / CDefaults.MAX_FONT_RESOLUTION)
          layout.setText(font,text)
            if(selected) {
                sprite.draw(spriteBatch)
            }
            font.draw(
                spriteBatch,
                text,
                position.x - layout.width / 2f,
                position.y + layout.height / 2f
            )
        }
        font.data.setScale(1f)
    }

    override fun update() {
        if(translationVector.x != 0f || translationVector.y != 0f) {
            position.add(translationVector)
        }
        translationVector.setZero()
        anchor?.apply(this)
        // this helps when resolving for collisions
        sprite.setOrigin(position.x , position.y)
        sprite.setSize(layout.width * 1.1f , layout.height * 2f )
        sprite.setOriginCenter()
        sprite.color = CDefaults.LABEL_SELECTED_COLOR
        sprite.setPosition(position.x - sprite.width /2f,position.y - sprite.height / 2f)
        // to make things easier self detach or attach if the anchor is available on delete, undo or redo
        anchor?.also {
            if(it.anchorEntity.isRemoved){
                detachSelf()
            }else if(!it.anchorEntity.isRemoved && isRemoved){
                attachSelf()
            }
        }
    }

    override fun attachSelf() {
        super.attachSelf()
        scene.getLayerById(layerId.name).also {  layer->
            layer.attachChild(this)
        }
    }

    override fun contains(entity: CNode): CollectableEntity? {
      val parentCollides = super.contains(entity)
        if(parentCollides != null){
            return parentCollides
        }
        if(sprite.boundingRectangle.overlaps(entity.getBoundingBox())){
            return collectableEntity
        }
        data.forEach {
            if(it is CNode){
                val childCollides = it.contains(entity)
                if(childCollides != null){
                    return childCollides
                }
            }
        }
        return null
    }

    override fun contains(rect: Rectangle): CollectableEntity? {
       val parentCollides = super.contains(rect)
        if(parentCollides != null){
            return parentCollides
        }
        data.forEach {
            if(it is CNode){
                val childCollides = it.contains(rect)
                if(childCollides != null){
                    return childCollides
                }
            }
        }
        return null
    }

    override fun contains(x: Float, y: Float): CollectableEntity? {
        return super.contains(x, y)
    }

    override fun updatePosition(x: Float, y: Float) {
        position.set(x,y)
    }
    override fun getPosition(): Vector2 {
        return position
    }

    override fun clone(): CLabel{
        return CLabel(font,fontSize,text,position.x, position.y, scene, layerId).also{ it.color = color }
    }

}
