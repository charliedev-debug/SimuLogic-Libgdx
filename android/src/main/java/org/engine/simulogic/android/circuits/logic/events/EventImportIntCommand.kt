package org.engine.simulogic.android.circuits.logic.events
import com.badlogic.gdx.graphics.g2d.BitmapFont
import org.engine.simulogic.android.circuits.logic.ComponentManager
import org.engine.simulogic.android.circuits.logic.Connection
import org.engine.simulogic.android.circuits.storage.ProjectOptions
import org.engine.simulogic.android.circuits.tools.Command
import org.engine.simulogic.android.events.CollectableEntity
import org.engine.simulogic.android.events.CollisionDetector.CollisionItem
import org.engine.simulogic.android.events.MotionGestureListener
import org.engine.simulogic.android.scene.PlayGroundScene

class EventImportIntCommand(private val projectOptions: ProjectOptions,
                            private val masked: Boolean,
                            private val id:String,
                            private val font: BitmapFont,
                            private val parentConnection: Connection,
                            private val gestureListener: MotionGestureListener,
                            private val scene: PlayGroundScene) : Command() {

    override fun execute() {
        val ioConnection = Connection()
        ComponentManager.readProject(projectOptions,gestureListener,ioConnection,font,scene)
        parentConnection.insertConnectionObject(ioConnection)

        ioConnection.forEach { circuit ->
            gestureListener.collisionDetector.selectedItems.add(
                CollectableEntity(
                    circuit,
                    circuit,
                    circuit.value
                )
            )
        }
        if(masked) {
            // import indirectly with the integrated circuit event, this prevents us from rewriting undo/redo routines
            EventIntegratedCircuitCommand(gestureListener.rectPointer.getPosition(),
                font, id, parentConnection,gestureListener,scene).execute()
        }else{
            //group all the IC items only
            gestureListener.insertGroup(gestureListener.rectPointer.getPosition())
        }

    }
}
