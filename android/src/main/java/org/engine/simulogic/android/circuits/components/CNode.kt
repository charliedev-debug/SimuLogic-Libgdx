package org.engine.simulogic.android.circuits.components

import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.g2d.Sprite
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.math.Rectangle
import com.badlogic.gdx.math.Vector2
import com.badlogic.gdx.math.Vector3
import org.engine.simulogic.android.circuits.components.gates.CSignal
import org.engine.simulogic.android.circuits.components.interfaces.ICollidable
import org.engine.simulogic.android.circuits.components.interfaces.IExecutable
import org.engine.simulogic.android.circuits.components.other.CAnchor
import org.engine.simulogic.android.circuits.components.other.CLabel
import org.engine.simulogic.android.scene.Entity

open class CNode : Entity(), ICollidable,IExecutable{
    protected lateinit var sprite : Sprite
    companion object{
        val INPUT_SIGNAL_INDEX = 0
        val OUTPUT_SIGNAL_A = 1
        val OUTPUT_SIGNAL_B = 2
        val OUTPUT_SIGNAL_C = 3
        val SIGNAL_ACTIVE = 1
        val SIGNAL_INACTIVE = 0
    }
    private val centerPosition = Vector2()
    val translationVector = Vector2()
    var enableRotation = true
    override fun updatePosition(x: Float, y: Float) {
        sprite.apply {
            setOrigin(x, y)
            setSize(sprite.width, sprite.height)
            setOriginCenter()
            if(enableRotation) {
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
            }
            setPosition(x - sprite.width / 2f, y - sprite.height / 2f)
        }
    }

    override fun setSize(width: Float, height: Float) {
            sprite.setSize(width, height)
    }

    open fun rotateRight(){
        rotationDirection = (rotationDirection + 1) % 4
        updatePosition(getPosition().x, getPosition().y)
    }

    fun adjustRotation(){
        updatePosition(getPosition().x, getPosition().y)
    }

    override fun updatePosition(position: Vector2) {
        updatePosition(position.x,position.y)
    }

    override fun updatePosition(position: Vector3) {
        updatePosition(position.x,position.y)
    }

    open fun reset(){
        signals.forEach {
            it.reset()
        }
        value = 0
    }

    override fun update() {
        if(translationVector.x != 0f || translationVector.y != 0f) {
            centerPosition.add(translationVector)
            updatePosition(centerPosition)
        }
        translationVector.setZero()
    }
    override fun draw(spriteBatch: SpriteBatch) {

        data.forEach {
            if(isVisible) {
                it.draw(spriteBatch)
            }
        }

        if(isVisible) {
            sprite.draw(spriteBatch)
        }
    }

    override fun updateColor(color: Color) {
        sprite.color = color
    }

    override fun getPosition(): Vector2 {
        centerPosition.set(sprite.x + sprite.width / 2f, sprite.y + sprite.height / 2f)
        return centerPosition
    }

    override fun getCenter(): Vector2 {
        return  centerPosition.set(sprite.x, sprite.y)
    }

    override fun contains(x: Float, y: Float): CNode? {
         if(sprite.boundingRectangle.contains(x, y) && collidable){
             return this
         }
        return null
    }

    override fun contains(entity: CNode): CNode? {
        if(sprite.boundingRectangle.overlaps(entity.sprite.boundingRectangle) && collidable){
            return this
        }
        return null
    }

    override fun contains(rect: Rectangle): CNode? {
        if(sprite.boundingRectangle.overlaps(rect) && collidable){
            return this
        }
        return null
    }

    fun getBoundingBox():Rectangle{
        return sprite.boundingRectangle
    }

    open fun toggleAction(){

    }

    override fun getWidth():Float{
        return sprite.width
    }

    override fun getHeight():Float{
        return sprite.height
    }

    override fun execute() {}

}
