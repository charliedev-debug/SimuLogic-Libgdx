package org.engine.simulogic.android.events

import org.engine.simulogic.android.circuits.components.CNode
import org.engine.simulogic.android.circuits.logic.ListNode

data class CollectableEntity(var caller: ListNode? = null,var node: ListNode? = null, val subject: CNode)
