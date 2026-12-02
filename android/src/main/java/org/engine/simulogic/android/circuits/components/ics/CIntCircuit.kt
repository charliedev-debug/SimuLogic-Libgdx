package org.engine.simulogic.android.circuits.components.ics

import com.badlogic.gdx.graphics.g2d.BitmapFont
import com.badlogic.gdx.graphics.g2d.Sprite
import com.badlogic.gdx.graphics.g2d.TextureAtlas
import com.badlogic.gdx.math.Rectangle
import org.engine.simulogic.android.circuits.components.CDefaults
import org.engine.simulogic.android.circuits.components.CDefaults.Companion.LINE_MARKER_INACTIVE
import org.engine.simulogic.android.circuits.components.CNode
import org.engine.simulogic.android.circuits.components.CTypes
import org.engine.simulogic.android.circuits.components.gates.CSignal
import org.engine.simulogic.android.circuits.components.lines.CLine
import org.engine.simulogic.android.circuits.components.other.CAnchor
import org.engine.simulogic.android.circuits.components.other.CLabel
import org.engine.simulogic.android.circuits.components.other.CSprite
import org.engine.simulogic.android.circuits.logic.Connection
import org.engine.simulogic.android.circuits.logic.Executor
import org.engine.simulogic.android.circuits.logic.ListNode
import org.engine.simulogic.android.circuits.theme.EnvironmentTheme
import org.engine.simulogic.android.scene.LayerEnums
import org.engine.simulogic.android.scene.PlayGroundScene
import kotlin.math.max
import kotlin.math.pow

class CIntCircuit (x:Float, y:Float,rotationDirection:Int, private val title:String, private val font: BitmapFont, private val connection: Connection, private val scene: PlayGroundScene) :CNode(){

    private val lines = mutableListOf<CLine>()
    private val signalLineMarkers = mutableListOf<CLine>()
    private val signalSignalLabelMarker = mutableListOf<ListNode>()
    private var textTitleLabel: ListNode?= null
    private var centerLabelBanner : CSprite? = null
    private var previousActiveOutput: CSignal? = null
    val intCircuitConnection: Connection = Connection()
    private val executor = Executor(intCircuitConnection)
    private var topIO = mutableListOf<ListNode>()
    private var bottomIO = mutableListOf<ListNode>()
    private var leftIO = mutableListOf<ListNode>()
    private var rightIO = mutableListOf<ListNode>()
    private var ioList = mutableListOf<ListNode>()
    private var ioLabels = mutableListOf<ListNode?>()
    private var ioTopCount = 0
    private var ioBottomCount = 0
    private var ioLeftCount = 0
    private var ioRightCount = 0
    constructor(x:Float, y:Float, title:String, font: BitmapFont, connection: Connection, scene: PlayGroundScene):this(x, y, ROTATE_RIGHT, title, font,connection, scene)
    init {
        val textureAtlas = scene.assetManager.get("${EnvironmentTheme.name}.atlas", TextureAtlas::class.java)
        val spriteRegion = textureAtlas.findRegion("TRANSPARENT")
        type = CTypes.INTEGRATED_CIRCUIT
        var maxWidth = CDefaults.muxerSignalSpacing * 2f
        var maxHeight = CDefaults.muxerSignalSpacing * 2f
        this.rotationDirection = rotationDirection

        // change the rotation direction for later processing but don't transform the sprite
        this.enableRotation = false
        sprite = Sprite(spriteRegion).apply {
            setOrigin(x , y)
            setSize(maxWidth, maxHeight)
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
            setPosition(x - maxWidth / 2f,y - maxHeight / 2f)
        }

        scene.getLayerById(LayerEnums.GATE_LAYER.name).also { layer ->
            layer.attachChild(this)
        }
        /*scene.getLayerById(LayerEnums.GATE_LAYER.name).also { layer ->
            centerLabelBanner = CSprite(x, y, 100f, 50f,centerLabelTexture, EnvironmentTheme.colorOnBackground,scene).also {
                layer.attachChild(it)
            }
        }*/


        ListNode(CLabel(font, 50f, "IC", x, y, scene).also {
            it.color = EnvironmentTheme.colorOnBackground
            it.anchor = CAnchor(this, CAnchor.ALIGN_TOP_LEFT)
        }).also { node ->
            node.value.collidable = false
            textTitleLabel = node
        }

    }

    fun buildIntegratedCircuit(){
        var maxWidth = 0f
        var maxHeight = 0f
        val lineWidth = 2f
        intCircuitConnection.onEach { circuit->
            if(circuit.value is CCircuitIO){
                when(circuit.value.ioDirection){
                    CCircuitIO.INPUT_TOP, CCircuitIO.OUTPUT_TOP ->{
                        topIO.add(circuit)
                        ioList.add(circuit)
                    }
                    CCircuitIO.INPUT_BOTTOM, CCircuitIO.OUTPUT_BOTTOM ->{
                        bottomIO.add(circuit)
                        ioList.add(circuit)
                    }
                    CCircuitIO.INPUT_LEFT, CCircuitIO.OUTPUT_LEFT ->{
                        leftIO.add(circuit)
                        ioList.add(circuit)
                    }
                    CCircuitIO.INPUT_RIGHT, CCircuitIO.OUTPUT_RIGHT ->{
                        rightIO.add(circuit)
                        ioList.add(circuit)
                    }
                }
            }
        }
        ioTopCount = topIO.size
        ioBottomCount = bottomIO.size
        ioLeftCount = leftIO.size
        ioRightCount = rightIO.size
        when(rotationDirection){
            ROTATE_RIGHT->{
                maxWidth = ioTopCount * CDefaults.muxerSignalSpacing
                maxHeight = ioRightCount * CDefaults.muxerSignalSpacing
            }
            ROTATE_LEFT->{
                maxWidth = max(ioTopCount * CDefaults.muxerSignalSpacing,ioBottomCount * CDefaults.muxerSignalSpacing)
                maxHeight = ioRightCount * CDefaults.muxerSignalSpacing
            }
            ROTATE_TOP->{
                maxWidth = max(ioTopCount * CDefaults.muxerSignalSpacing , ioBottomCount * CDefaults.muxerSignalSpacing)
                maxHeight = ioRightCount * CDefaults.muxerSignalSpacing
            }
            ROTATE_BOTTOM->{
                maxWidth = ioTopCount * CDefaults.muxerSignalSpacing
                maxHeight = max(ioBottomCount * CDefaults.muxerSignalSpacing,ioRightCount * CDefaults.muxerSignalSpacing)
            }
        }
         maxWidth = max(CDefaults.muxerSignalSpacing * 2f, maxWidth)
         maxHeight = max(CDefaults.muxerSignalSpacing * 2f, maxHeight)
        // top and bottom signals
        for( i in 0 until ioTopCount){
            val io = ioList[i].value as CCircuitIO
            CSignal(getCenter().x, getCenter().y,
                when(io.ioDirection){
                    CCircuitIO.INPUT_TOP, CCircuitIO.INPUT_BOTTOM,CCircuitIO.INPUT_LEFT,CCircuitIO.INPUT_RIGHT->{
                        CTypes.SIGNAL_IN
                    }else -> CTypes.SIGNAL_OUT }, i, scene).also { signal->
                signals.add(signal)
            }
        }
        for( i in ioTopCount until ioTopCount + ioBottomCount){
            val io = ioList[i].value as CCircuitIO
            CSignal(getCenter().x, getCenter().y, when(io.ioDirection){
                CCircuitIO.INPUT_TOP, CCircuitIO.INPUT_BOTTOM,CCircuitIO.INPUT_LEFT,CCircuitIO.INPUT_RIGHT->{
                    CTypes.SIGNAL_IN
                }else -> CTypes.SIGNAL_OUT },  i, scene).also { signal->
                signals.add(signal)
            }
        }

        // left and right signals
        for( i in ioTopCount + ioBottomCount until ioTopCount + ioBottomCount + ioLeftCount){
            val io = ioList[i].value as CCircuitIO
            CSignal(getCenter().x, getCenter().y, when(io.ioDirection){
                CCircuitIO.INPUT_TOP, CCircuitIO.INPUT_BOTTOM,CCircuitIO.INPUT_LEFT,CCircuitIO.INPUT_RIGHT->{
                    CTypes.SIGNAL_IN
                }else -> CTypes.SIGNAL_OUT },  i, scene).also { signal->
                signals.add(signal)
            }
        }
        for( i in ioTopCount + ioBottomCount + ioLeftCount until ioTopCount + ioBottomCount + ioLeftCount + ioRightCount){
            val io = ioList[i].value as CCircuitIO
            CSignal(getCenter().x, getCenter().y, when(io.ioDirection){
                CCircuitIO.INPUT_TOP, CCircuitIO.INPUT_BOTTOM,CCircuitIO.INPUT_LEFT,CCircuitIO.INPUT_RIGHT->{
                    CTypes.SIGNAL_IN
                }else -> CTypes.SIGNAL_OUT },  i, scene).also { signal->
                signals.add(signal)
            }
        }

        signals.forEach {
            attachChild(it)
        }

        signals.forEachIndexed { index, signal ->
            val anchoredLabel = ioList[index].value.anchoredText
            if(anchoredLabel != null) {
                ListNode(
                    CLabel(
                        font,
                        anchoredLabel.fontSize,
                        anchoredLabel.text,
                        signal.getPosition().x,
                        signal.getPosition().y,
                        scene
                    ).also {
                        it.color = EnvironmentTheme.colorOnBackground
                        it.anchor = CAnchor(signal, anchoredLabel.anchor?.alignment?: CAnchor.ALIGN_TOP_LEFT)
                    }).also { node ->
                    node.value.collidable = false
                    ioLabels.add(node)
                }
            }else{
                ioLabels.add(null)
            }
        }

        maxWidth = max(CDefaults.muxerSignalSpacing * 2f, maxWidth)
        maxHeight = max(CDefaults.muxerSignalSpacing * 2f, maxHeight)

        scene.getLayerById(LayerEnums.CONNECTION_LAYER.name).also { layer->
            // bottom line
            lines.add(CLine(getCenter().x, getCenter().y, getCenter().x + maxWidth,getCenter().y,lineWidth * 2f))
            // top line
            lines.add(CLine(getCenter().x,getCenter().y + maxHeight,getCenter().x + maxWidth,getCenter().y + maxHeight,lineWidth * 2f))
            // left line
            lines.add(CLine(getCenter().x ,getCenter().y,getCenter().x , getCenter().y + maxHeight,lineWidth * 2f))
            // right line
            lines.add(CLine(getCenter().x + maxWidth,getCenter().y,getCenter().x + maxWidth, getCenter().y + maxHeight,lineWidth * 2f))

            for(i in 0 until ioTopCount + ioBottomCount + ioLeftCount + ioRightCount){
                val signal = signals[i]
                CLine(signal.getPosition().x, signal.getPosition().y,signal.getPosition().x, signal.getPosition().y - CDefaults.muxerSignalSpacing * 2f, lineWidth).also { line->
                    signalLineMarkers.add(line)
                    lines.add(line)
                }
            }
            lines.forEach {
                layer.attachChild(it)
            }
        }
    }

    infix fun Int.pow(exponent: Int): Int {
        return this.toDouble().pow(exponent.toDouble()).toInt()
    }

    override fun execute() {
        for( i in 0 until ioTopCount) {
            val io = ioList[i].value as CCircuitIO
            if(io.ioDirection == CCircuitIO.INPUT_TOP){
                io.signals[1].value = signals[i].value
            }else if(io.ioDirection == CCircuitIO.OUTPUT_TOP){
                signals[i].value = io.signals[0].value
            }
        }

        for( i in ioTopCount until ioTopCount + ioBottomCount) {
            val io = ioList[i].value as CCircuitIO
            if(io.ioDirection == CCircuitIO.INPUT_BOTTOM){
                io.signals[1].value = signals[i].value
            }else if(io.ioDirection == CCircuitIO.OUTPUT_BOTTOM){
                signals[i].value = io.signals[0].value
            }
        }

        for( i in ioTopCount + ioBottomCount until ioTopCount + ioBottomCount + ioLeftCount) {
            val io = ioList[i].value as CCircuitIO
            if(io.ioDirection == CCircuitIO.INPUT_LEFT){
                io.signals[1].value = signals[i].value
            }else if(io.ioDirection == CCircuitIO.OUTPUT_LEFT){
                signals[i].value = io.signals[0].value
            }
        }
        for( i in ioTopCount + ioBottomCount + ioLeftCount until ioTopCount + ioBottomCount + ioLeftCount + ioRightCount) {
            val io = ioList[i].value as CCircuitIO
            if(io.ioDirection == CCircuitIO.INPUT_RIGHT){
                io.signals[1].value = signals[i].value
            }else if(io.ioDirection == CCircuitIO.OUTPUT_RIGHT){
                signals[i].value = io.signals[0].value
            }
        }
        executor.execute()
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
            centerLabelBanner?.also {
                layer.attachChild(it)
            }
        }
        textTitleLabel?.attachSelf()
        signalSignalLabelMarker.forEach {
            it.attachSelf()
        }
    }

    override fun rotateRight() {
        rotationDirection = (rotationDirection + 1) % 4
    }

    override fun detachSelf() {
        super.detachSelf()
        lines.forEach { it.detachSelf() }
        signals.forEach { it.detachSelf() }
        centerLabelBanner?.detachSelf()
        textTitleLabel?.detachSelf()
        signalSignalLabelMarker.forEach {
            it.detachSelf()
        }
    }

    override fun update() {
        super.update()
        if(selected){
            updateColor(CDefaults.GATE_UNSELECTED_COLOR)
        }else{
            updateColor(CDefaults.LED_INACTIVE_COLOR)
        }

        val maxWidth = max(max(ioBottomCount * CDefaults.muxerSignalSpacing,ioTopCount * CDefaults.muxerSignalSpacing),
            CDefaults.muxerSignalSpacing * 2f)
        val selectorHeight = max(max(ioRightCount * CDefaults.muxerSignalSpacing,ioLeftCount * CDefaults.muxerSignalSpacing),
            CDefaults.muxerSignalSpacing * 2f)
        val zoomOffset = lines[0].zoomFactor * lines[0].lineWidth / 2f

        when(rotationDirection){

            ROTATE_RIGHT->{
                if(ioTopCount != 0) {
                    arrangeIOTop(signalLineMarkers, 0, ioTopCount)
                }
                if(ioBottomCount != 0) {
                    arrangeIOBottom(signalLineMarkers, ioTopCount, ioTopCount + ioBottomCount)
                }
                if(ioLeftCount != 0) {
                    arrangeIOLeft(
                        signalLineMarkers,
                        ioTopCount + ioBottomCount,
                        ioTopCount + ioBottomCount + ioLeftCount
                    )
                }
                if(ioRightCount != 0) {
                    arrangeIORight(
                        signalLineMarkers,
                        ioTopCount + ioBottomCount + ioLeftCount,
                        ioTopCount + ioBottomCount + ioLeftCount + ioRightCount
                    )
                }
                resizeLayout(maxWidth, selectorHeight)
            }
            ROTATE_LEFT->{

            }
            ROTATE_TOP->{

            }
            ROTATE_BOTTOM->{

            }
        }

        // bottom line
        lines[0].updatePosition(getCenter().x, getCenter().y, getCenter().x + maxWidth,getCenter().y)
        // top line
        lines[1].updatePosition(getCenter().x,getCenter().y + selectorHeight,
            getCenter().x + maxWidth,getCenter().y + selectorHeight)
        // left line
        lines[2].updatePosition(getCenter().x ,lines[0].y1 - zoomOffset,getCenter().x , lines[1].y2  + zoomOffset)
        // right line
        lines[3].updatePosition(getCenter().x + maxWidth,lines[0].y1 - zoomOffset,
            getCenter().x + maxWidth, lines[1].y2  + zoomOffset)

        lines.forEach {
            it.color = (if(selected) CDefaults.GATE_SELECTED_COLOR else LINE_MARKER_INACTIVE)
        }

        data.forEach {
            it.update()
        }

        textTitleLabel?.update()
        ioLabels.onEach {
            it?.update()
        }
        centerLabelBanner?.updatePosition(getPosition())
    }

    fun resizeLayout(layoutWidth: Float, layoutHeight: Float){
        setSize(layoutWidth,layoutHeight)
        //updatePosition(getPosition())
    }

    fun arrangeIOTop(dataMarkers: MutableList<CLine>,start:Int, end:Int){
        val range = end - start
        val offsetLeft = (sprite.width / range) / 2f
        // update input data input
        for( (counter, i) in (start until end).withIndex()){
            val signal = signals[i]
            signal.updatePosition(getCenter().x + counter * CDefaults.muxerSignalSpacing + offsetLeft,getCenter().y + sprite.height  + CDefaults.muxerSignalSpacing)
            dataMarkers[i].updatePosition(signal.getPosition().x, signal.getPosition().y,signal.getPosition().x, signal.getPosition().y - CDefaults.muxerSignalSpacing * 2f)
        }
    }

    fun arrangeIOBottom(dataMarkers: MutableList<CLine>,start:Int, end:Int){
        val range = end - start
        val offsetCenterX = (sprite.width / range) / 2f
        for( (counter, i) in (start  until end).withIndex()){
            val signal = signals[i]
            signal.updatePosition(getCenter().x + counter * CDefaults.muxerSignalSpacing + offsetCenterX,getCenter().y - CDefaults.muxerSignalSpacing)
            dataMarkers[i].updatePosition(signal.getPosition().x, signal.getPosition().y,signal.getPosition().x, signal.getPosition().y + CDefaults.muxerSignalSpacing * 2f)
        }
    }

    fun arrangeIOLeft(dataMarkers: MutableList<CLine>,start:Int, end:Int){
        val range = end - start
        val offsetTop =  (sprite.height / range ) / 2f
        for((counter, i) in (start until end).withIndex()){
            val signal = signals[i]
            signal.updatePosition(getCenter().x  - CDefaults.muxerSignalSpacing,getCenter().y + counter * CDefaults.muxerSignalSpacing + offsetTop )
            dataMarkers[i].updatePosition(signal.getPosition().x, signal.getPosition().y,signal.getPosition().x + CDefaults.muxerSignalSpacing * 2f, signal.getPosition().y )
        }
    }

    fun arrangeIORight(dataMarkers: MutableList<CLine>,start:Int, end:Int){
        val range = end - start
        val offsetTop =  (sprite.height / range ) / 2f
        for((counter, i) in (start until end).withIndex()){
            val signal = signals[i]
            signal.updatePosition(getCenter().x + sprite.width + CDefaults.muxerSignalSpacing,getCenter().y + counter * CDefaults.muxerSignalSpacing + offsetTop)
            dataMarkers[i].updatePosition(signal.getPosition().x, signal.getPosition().y,signal.getPosition().x - CDefaults.muxerSignalSpacing * 2f, signal.getPosition().y )
        }
    }

    override fun contains(entity: CNode): CNode? {
        val parentCollides = super.contains(entity)
        if(parentCollides != null){
            return parentCollides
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

    override fun contains(rect: Rectangle): CNode? {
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

    override fun contains(x: Float, y: Float): CNode? {
        return super.contains(x, y)
    }

    override fun clone(): CNode {
        return CIntCircuit(getPosition().x, getPosition().y,rotationDirection, title, font, connection,scene).also { circuitCopy ->
            intCircuitConnection.onEach {
                circuitCopy.intCircuitConnection.insertNode(it)
            }
        }
    }
}
