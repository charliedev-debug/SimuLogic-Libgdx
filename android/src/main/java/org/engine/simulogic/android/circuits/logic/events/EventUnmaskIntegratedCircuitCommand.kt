package org.engine.simulogic.android.circuits.logic.events

import org.engine.simulogic.android.circuits.components.ics.CIntCircuit
import org.engine.simulogic.android.circuits.logic.ListNode
import org.engine.simulogic.android.circuits.tools.Command
import org.engine.simulogic.android.events.CollisionDetector.CollisionItem
import org.engine.simulogic.android.events.MotionGestureListener

class EventUnmaskIntegratedCircuitCommand (private val gestureListener: MotionGestureListener) : Command() {

    override fun execute() {
        val data = mutableListOf<CIntCircuit>()
        gestureListener.collisionDetector.selectedItems.forEach {node->
            if(node.subject is CIntCircuit){
                data.add(node.subject)
                // make all masked components visible
                node.subject.intCircuitConnection.forEach { circuit->
                    circuit.value.isVisible = true
                }
            }
        }
        // delete all created integrated circuits
        gestureListener.delete()
        data.onEach { intCircuit ->
         //group all the IC items
         intCircuit.intCircuitConnection.forEach {  circuit->
             gestureListener.collisionDetector.selectedItems.add(CollisionItem(circuit, circuit.value))
         }
         gestureListener.insertGroup(intCircuit.getPosition())
        }
        data.clear()
    }
}
