package org.engine.simulogic.android.circuits.components.other
import com.badlogic.gdx.graphics.Color
import org.engine.simulogic.android.circuits.components.CDefaults
import org.engine.simulogic.android.circuits.components.CNode
import org.engine.simulogic.android.circuits.components.gates.CSignal
import org.engine.simulogic.android.circuits.components.lines.LineMarker
import org.engine.simulogic.android.scene.Entity
import org.engine.simulogic.android.scene.PlayGroundScene
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sign

class CRangeLine(val start: CNode, val end: CNode, val parentLine: LineMarker,  color: Color, private val scene: PlayGroundScene)
    : CRect(0f,0f, CDefaults.signalIconRadius, CDefaults.signalIconRadius,color,scene) {
    var direction = 0
    var isMovable = true
    fun setVisibility(visible: Boolean){
        isVisible = visible
        start.selected = visible
        end.selected = visible
    }

    override fun reset() {
        isVisible = false
        start.selected = false
        end.selected = false
    }

    override fun update() {
        super.update()
        direction = if(start.getPosition().x == end.getPosition().x) 0 else if ( start.getPosition().y == end.getPosition().y) 1 else -1
        when (direction) {
            0 -> {
                val distanceY = abs(start.getPosition().y - end.getPosition().y )
                val offsetY = max(start.getHeight() + end.getHeight(),0f)
                if(distanceY > offsetY) {
                    setSize(
                        CDefaults.signalIconRadius,
                        distanceY - offsetY
                    )
                }else{
                    setSize(CDefaults.signalIconRadius, distanceY)
                }
            }
            1 -> {
                val distanceX = abs(start.getPosition().x - end.getPosition().x)
                val offsetX= max(start.getWidth() + end.getWidth(), 0f)
                if(distanceX > offsetX){
                    setSize(distanceX - offsetX, CDefaults.signalIconRadius)
                }else {
                    setSize(distanceX, CDefaults.signalIconRadius)
                }
            }
            else -> isVisible = false

        }
        if(!selected) {
            updatePosition(
                start.getPosition().x + (end.getPosition().x - start.getPosition().x) / 2f,
                start.getPosition().y + (end.getPosition().y - start.getPosition().y ) / 2f
            )
        }
    }

    override fun updatePosition(x: Float, y: Float) {
        if(selected && isMovable){
            when(direction){
                0 ->{
                    super.updatePosition(x, getPosition().y)
                    // move the component and the node or simply move the nodes only
                    when (start) {
                        parentLine.signals.first() -> {
                            parentLine.from.value.also {
                                val dirX = sign(it.getPosition().x - getPosition().x)
                                it.updatePosition(it.getCenter().x + (getCenter().x - it.getCenter().x) + (it.getWidth() / 2f * dirX),
                                    it.getPosition().y
                                )
                                isVisible = false
                            }
                        }
                        parentLine.signals.last() -> {
                            parentLine.to.value.also {
                                val dirX = sign(it.getPosition().x - getPosition().x)
                                it.updatePosition(it.getCenter().x + (getCenter().x - it.getCenter().x) + (it.getWidth() / 2f * dirX),
                                    it.getPosition().y
                                )
                                isVisible = false
                            }
                        }
                        else -> {
                            start.updatePosition(x, start.getPosition().y)
                            end.updatePosition(x, end.getPosition().y)
                        }
                    }
                }

                1 ->{
                    super.updatePosition(getPosition().x, y)
                    // move the component and the node or simply move the nodes only
                    when (start) {
                        parentLine.signals.first()-> {
                            parentLine.from.value.also {
                                val dirY = sign(it.getPosition().y - getPosition().y)
                                it.updatePosition(it.getPosition().x,it.getCenter().y +
                                    (getCenter().y - it.getCenter().y) + (it.getHeight() / 2f * dirY))
                            }
                            isVisible = false
                        }
                        parentLine.signals.last() -> {
                            parentLine.to.value.also {
                                val dirY = sign(it.getPosition().y - getPosition().y)
                                it.updatePosition(it.getPosition().x ,it.getCenter().y +
                                    (getCenter().y - it.getCenter().y) + (it.getHeight() / 2f * dirY))
                            }
                            isVisible = false
                        }
                        else -> {
                            start.updatePosition(start.getPosition().x, y)
                            end.updatePosition(end.getPosition().x, y)
                        }
                    }

                }

            }
        }else{
            if(isMovable){
                super.updatePosition(x,y)
            }else {
                super.updatePosition(
                    start.getPosition().x + (end.getPosition().x - start.getPosition().x) / 2f,
                    start.getPosition().y + (end.getPosition().y - start.getPosition().y) / 2f
                )
               /* when(direction){
                    0->{
                        super.updatePosition(
                            start.getPosition().x + (end.getPosition().x - start.getPosition().x) / 2f,
                            start.getPosition().y + (end.getPosition().y - start.getPosition().y) / 2f
                        )
                        if(start is CSignal){
                            if(start.parent == parentLine){
                                parentLine.from.also {
                                    it.value.updatePosition((x - it.value.getPosition().x),it.value.getPosition().y)
                                }

                            }
                        }
                    }

                    1->{
                        super.updatePosition(
                            start.getPosition().x + (end.getPosition().x - start.getPosition().x) / 2f,
                            start.getPosition().y + (end.getPosition().y - start.getPosition().y) / 2f
                        )
                        if(start is CSignal){
                            if(start.parent == parentLine){
                                parentLine.from.also {
                                    it.value.updatePosition(it.value.getPosition().x,(y - it.value.getPosition().y))
                                }

                            }
                        }
                    }
                }*/

            }
        }
       /* when(direction){
            0 ->{
                super.updatePosition(getPosition().x, y)
            }
            1 ->{
                super.updatePosition(x, getPosition().y)
            }
            else-> super.updatePosition(x, y)
        }*/
    }
}
