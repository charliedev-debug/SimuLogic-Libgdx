package org.engine.simulogic.android.circuits.components.interfaces

import com.badlogic.gdx.math.Rectangle
import org.engine.simulogic.android.circuits.components.CNode
import org.engine.simulogic.android.events.CollectableEntity

interface ICollidable {

    fun contains(x:Float, y:Float):CollectableEntity?
    fun contains(entity: CNode): CollectableEntity?
    fun contains(rect: Rectangle): CollectableEntity?

}
