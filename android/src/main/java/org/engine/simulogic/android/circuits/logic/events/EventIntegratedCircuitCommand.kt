package org.engine.simulogic.android.circuits.logic.events

import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.math.Vector2
import org.engine.simulogic.android.circuits.components.ics.CCircuitIO
import org.engine.simulogic.android.circuits.components.ics.CIntCircuit
import org.engine.simulogic.android.circuits.logic.Connection
import org.engine.simulogic.android.circuits.logic.ListNode
import org.engine.simulogic.android.circuits.tools.Command
import org.engine.simulogic.android.circuits.tools.InsertCommand
import org.engine.simulogic.android.events.MotionGestureListener
import org.engine.simulogic.android.scene.PlayGroundScene

class EventIntegratedCircuitCommand (private val position: Vector2,
                                     private val font: BitmapFont,
                                     private val id:String,
                                     private val connection: Connection,
                                     private val gestureListener: MotionGestureListener,
                                     private val scene: PlayGroundScene) : Command() {

    override fun execute() {
        if(gestureListener.collisionDetector.isEmpty() && gestureListener.rangeSelect.isEmpty()) return
        val commandHistory = gestureListener.commandHistory
        ListNode(CIntCircuit(position.x, position.y, id, font, connection, scene).also { circuit ->

            // only insert components, ignore lines and signals
            gestureListener.collisionDetector.selectedItems.onEach{item->

                item.caller?.value?.also { circuit ->
                    if(circuit is CIntCircuit){
                        circuit.ioList.onEach {io->
                            io.value.isVisible = false
                        }
                        circuit.intCircuitConnection.onEach {
                            it.value.isVisible = false
                        }
                    }
                }

            }
            gestureListener.rangeSelect.rangeItems.onEach{item->
                if(item.caller.value is CIntCircuit){
                    item.caller.value.ioList.onEach {io->
                        io.value.isVisible = false
                    }
                    item.caller.value.intCircuitConnection.onEach {
                        it.value.isVisible = false
                    }
                }
            }
            gestureListener.collisionDetector.selectedItems.onEach { item->
                item.caller?.also { node ->
                    circuit.intCircuitConnection.insertNode(node)
                    if(node.value is CCircuitIO && node.value.isVisible){
                        circuit.ioList.add(node)
                    }
                    // hide all masked nodes
                    node.value.isVisible = false
                }

            }
            // in-case we selected this using the range selector
            gestureListener.rangeSelect.rangeItems.onEach { item->
                circuit.intCircuitConnection.insertNode(item.caller)
                if(item.caller.value is CCircuitIO && item.caller.value.isVisible){
                    circuit.ioList.add(item.caller)
                }
            }
            circuit.buildIntegratedCircuit()
        }).also { node ->
            connection.insertNode(node)
            commandHistory.execute(InsertCommand(node, connection))
        }
        gestureListener.collisionDetector.reset()
    }
}
