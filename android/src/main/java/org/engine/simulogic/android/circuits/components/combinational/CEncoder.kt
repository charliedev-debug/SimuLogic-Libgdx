package org.engine.simulogic.android.circuits.components.combinational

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
import org.engine.simulogic.android.circuits.logic.ListNode
import org.engine.simulogic.android.circuits.theme.EnvironmentTheme
import org.engine.simulogic.android.events.CollectableEntity
import org.engine.simulogic.android.scene.LayerEnums
import org.engine.simulogic.android.scene.PlayGroundScene
import kotlin.math.max
import kotlin.math.pow

class CEncoder (x:Float, y:Float,rotationDirection:Int, private val title:String, private val font: BitmapFont, private val connection: Connection, private val scene: PlayGroundScene) :CNode(){

    private val lines = mutableListOf<CLine>()
    private val signalLineMarkers = mutableListOf<CLine>()
    private val signalSignalLabelMarker = mutableListOf<ListNode>()
    private var inputDataCount = 16
    private var inputSelectorCount = 2
    private var outputDataCount = 2
    private var textTitleLabel: ListNode?= null
    private var centerLabelBanner : CSprite? = null
    private var centerLabelTexture = "2-1"
    private var conversionTable = arrayOf("0000","0001","0010","0011","0100","0101","0110","0111","1000","1001","1010","1011","1100","1101","1110","1111")
    constructor(x:Float, y:Float, title:String,font: BitmapFont,connection: Connection, scene: PlayGroundScene):this(x, y, ROTATE_RIGHT, title, font,connection, scene)
    init {
        val textureAtlas = scene.assetManager.get("${EnvironmentTheme.name}.atlas", TextureAtlas::class.java)
        val spriteRegion = textureAtlas.findRegion("TRANSPARENT")
        val lineWidth = 2f
        type = CTypes.ENCODER_4_2
        when(title){
            "ENCODE 16-4"->{
                inputDataCount = 0
                inputSelectorCount = 16
                outputDataCount = 4
                centerLabelTexture = "16-4"
                type = CTypes.ENCODER_16_4
            }

            "ENCODE 8-3"->{
                inputDataCount = 0
                inputSelectorCount = 8
                outputDataCount = 3
                centerLabelTexture = "8-3"
                type = CTypes.ENCODER_8_3
            }

            "ENCODE 4-2"->{
                inputDataCount = 0
                inputSelectorCount = 4
                outputDataCount = 2
                centerLabelTexture = "3-2"
                type = CTypes.ENCODER_4_2
            }

            "ENCODE 2-1"->{
                inputDataCount = 2
                inputSelectorCount = 1
                outputDataCount = 1
                centerLabelTexture = "2-1"
                type = CTypes.MULTIPLEXER_2_1
            }
        }
        var maxWidth = 0f
        var maxHeight = 0f
        this.rotationDirection = rotationDirection
        when(rotationDirection){
            ROTATE_RIGHT->{
                maxWidth = outputDataCount * CDefaults.muxerSignalSpacing
                maxHeight = inputSelectorCount * CDefaults.muxerSignalSpacing
            }
            ROTATE_LEFT->{
                maxWidth = max(outputDataCount * CDefaults.muxerSignalSpacing,inputDataCount * CDefaults.muxerSignalSpacing)
                maxHeight = inputSelectorCount * CDefaults.muxerSignalSpacing
            }
            ROTATE_TOP->{
                maxWidth = max(inputSelectorCount * CDefaults.muxerSignalSpacing , inputDataCount * CDefaults.muxerSignalSpacing)
                maxHeight = outputDataCount * CDefaults.muxerSignalSpacing
            }
            ROTATE_BOTTOM->{
                maxWidth = inputSelectorCount * CDefaults.muxerSignalSpacing
                maxHeight = max(outputDataCount * CDefaults.muxerSignalSpacing,inputDataCount * CDefaults.muxerSignalSpacing)
            }
        }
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


        val offsetLeft = (sprite.width - sprite.width * 0.5f / inputDataCount ) / inputDataCount
        val offsetTop = (sprite.height - sprite.height / inputSelectorCount) / inputSelectorCount
        val offsetCenterX = sprite.width * 0.5f / outputDataCount
        // create input data
        for( i in 0 until inputDataCount){
            CSignal(getCenter().x + i * sprite.width / inputDataCount + offsetLeft / 2f,
                getCenter().y + maxHeight + CDefaults.muxerSignalSpacing, CTypes.SIGNAL_IN,i,scene).also { signal ->
                signals.add(signal)
                ListNode(CLabel(font, 25f, "$i", x, y, scene).also {
                    it.color = EnvironmentTheme.colorOnBackground
                    it.anchor = CAnchor(signal, CAnchor.ALIGN_BOTTOM_RIGHT)
                }).also { node ->
                    node.value.collidable = false
                    signalSignalLabelMarker.add(node)
                }
            }
        }

        // create input selector
        for( i in 0 until inputSelectorCount){
            CSignal(getCenter().x  - CDefaults.muxerSignalSpacing,getCenter().y + i * sprite.height / inputSelectorCount + offsetTop / 2f,
                CTypes.SIGNAL_IN,inputDataCount + i,scene).also { signal->
                signals.add(signal)
                ListNode(CLabel(font, 25f, "S${i}", x, y, scene).also {
                    it.color = EnvironmentTheme.colorOnBackground
                    it.anchor = CAnchor(signal, CAnchor.ALIGN_TOP_RIGHT)
                }).also { node ->
                    node.value.collidable = false
                    signalSignalLabelMarker.add(node)
                }
            }
        }

        // create output data
        for( i in 0 until outputDataCount){
            CSignal(getCenter().x + i * CDefaults.muxerSignalSpacing + offsetCenterX,
                getCenter().y - CDefaults.muxerSignalSpacing, CTypes.SIGNAL_OUT,inputDataCount + inputSelectorCount + i,scene).also { signal ->
                signals.add(signal)
                ListNode(CLabel(font, 25f, "$i", x, y, scene).also {
                    it.color = EnvironmentTheme.colorOnBackground
                    it.anchor = CAnchor(signal, CAnchor.ALIGN_TOP_RIGHT)
                }).also { node ->
                    node.value.collidable = false
                    signalSignalLabelMarker.add(node)
                }
            }
        }


        signals.forEach {
            attachChild(it)
        }

        scene.getLayerById(LayerEnums.GATE_LAYER.name).also { layer ->
            layer.attachChild(this)
        }

        scene.getLayerById(LayerEnums.GATE_LAYER.name).also { layer ->
            centerLabelBanner = CSprite(x, y, CDefaults.muxerSignalSpacing * 0.9f, 50f,centerLabelTexture, EnvironmentTheme.colorOnBackground,scene).also {
                layer.attachChild(it)
            }
        }

        scene.getLayerById(LayerEnums.CONNECTION_LAYER.name).also { layer->
            // bottom line
            lines.add(CLine(getCenter().x, getCenter().y, getCenter().x + maxWidth,getCenter().y,lineWidth * 2f))
            // top line
            lines.add(CLine(getCenter().x,getCenter().y + maxHeight,getCenter().x + maxWidth,getCenter().y + maxHeight,lineWidth * 2f))
            // left line
            lines.add(CLine(getCenter().x ,getCenter().y,getCenter().x , getCenter().y + maxHeight,lineWidth * 2f))
            // right line
            lines.add(CLine(getCenter().x + maxWidth,getCenter().y,getCenter().x + maxWidth, getCenter().y + maxHeight,lineWidth * 2f))

            for(i in 0 until inputDataCount){
                val signal = signals[i]
                CLine(signal.getPosition().x, signal.getPosition().y,signal.getPosition().x, signal.getPosition().y - CDefaults.muxerSignalSpacing * 2f, lineWidth).also { line->
                    signalLineMarkers.add(line)
                    lines.add(line)
                }
            }

            for( i in inputDataCount until (inputDataCount+inputSelectorCount)){
                val signal = signals[i]
                CLine(signal.getPosition().x, signal.getPosition().y,signal.getPosition().x, signal.getPosition().y - CDefaults.muxerSignalSpacing * 2f, lineWidth).also { line->
                    signalLineMarkers.add(line)
                    lines.add(line)
                }
            }
            for(i in inputDataCount + inputSelectorCount until inputDataCount + inputSelectorCount + outputDataCount){
                val signal = signals[i]
                CLine(signal.getPosition().x, signal.getPosition().y,signal.getPosition().x, signal.getPosition().y + CDefaults.muxerSignalSpacing * 2f, lineWidth).also { line->
                    signalLineMarkers.add(line)
                    lines.add(line)
                }
            }
            lines.forEach {
                layer.attachChild(it)
            }
        }
        ListNode(CLabel(font, 50f, "ENCODE", x, y, scene).also {
            it.color = EnvironmentTheme.colorOnBackground
            it.anchor = CAnchor(this, CAnchor.ALIGN_TOP_LEFT)
        }).also { node ->
            node.value.collidable = false
            textTitleLabel = node
        }
    }


    infix fun Int.pow(exponent: Int): Int {
        return this.toDouble().pow(exponent.toDouble()).toInt()
    }

    private fun getActiveIndex():Int{
        var activeIndex = 0
        for((counter,i) in (inputDataCount until inputDataCount + inputSelectorCount).withIndex() ){
            signals[i].also{value->
                activeIndex +=  2.pow(counter) * value.value

            }
        }
        return activeIndex
    }

    override fun execute() {
        val startOutputIndex = inputDataCount + inputSelectorCount
        val endOutputIndex = inputDataCount + inputSelectorCount + outputDataCount
        for(i in (inputDataCount until inputDataCount + inputSelectorCount)){
            signals[i].also{value->
                if(value.value == SIGNAL_ACTIVE){
                    for((counter, signalIndex) in (startOutputIndex until endOutputIndex).withIndex() ){
                        val bitCount = conversionTable[i].length - 1
                        signals[signalIndex].value = if(conversionTable[i][bitCount - counter] == '0') SIGNAL_INACTIVE else SIGNAL_ACTIVE
                    }
                }
            }
        }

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
                it.attachSelf()
                layer.attachChild(it)
            }
        }
        textTitleLabel?.attachSelf()
        signalSignalLabelMarker.forEach {
            it.attachSelf()
        }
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
        var maxWidth = 0f
        var maxHeight = 0f
        val zoomOffset = lines[0].zoomFactor * lines[0].lineWidth / 2f
        when(rotationDirection){
            ROTATE_RIGHT->{
                maxWidth = max(outputDataCount * CDefaults.muxerSignalSpacing,inputDataCount * CDefaults.muxerSignalSpacing)
                maxHeight = inputSelectorCount * CDefaults.muxerSignalSpacing
                resizeLayout(maxWidth,maxHeight)
                // update input data input
                arrangeIOTop(signalLineMarkers, 0, inputDataCount)
                // update input selectors
                arrangeIOLeft(signalLineMarkers, inputDataCount, inputDataCount + inputSelectorCount)
                // update data output
                arrangeIOBottom(signalLineMarkers,inputDataCount + inputSelectorCount,inputDataCount + inputSelectorCount + outputDataCount)
            }

            ROTATE_LEFT->{
                maxWidth = max(outputDataCount * CDefaults.muxerSignalSpacing,inputDataCount * CDefaults.muxerSignalSpacing)
                maxHeight = inputSelectorCount * CDefaults.muxerSignalSpacing
                resizeLayout(maxWidth,maxHeight)
                // update input data input
                arrangeIOBottom(signalLineMarkers, 0, inputDataCount)
                // update input selectors
                arrangeIORight(signalLineMarkers, inputDataCount, inputDataCount + inputSelectorCount)
                // update data output
                arrangeIOTop(signalLineMarkers,inputDataCount + inputSelectorCount,inputDataCount + inputSelectorCount + outputDataCount)
            }

            ROTATE_TOP->{
                maxWidth = max(inputSelectorCount * CDefaults.muxerSignalSpacing , inputDataCount * CDefaults.muxerSignalSpacing)
                maxHeight = outputDataCount * CDefaults.muxerSignalSpacing
                resizeLayout(maxWidth,maxHeight)
                // update input data input
                arrangeIORight(signalLineMarkers, 0, inputDataCount)
                // update input selectors
                arrangeIOTop(signalLineMarkers, inputDataCount, inputDataCount + inputSelectorCount)
                // update data output
                arrangeIOLeft(signalLineMarkers,inputDataCount + inputSelectorCount,inputDataCount + inputSelectorCount + outputDataCount)

            }

            ROTATE_BOTTOM->{
                maxWidth = inputSelectorCount * CDefaults.muxerSignalSpacing
                maxHeight = max(outputDataCount * CDefaults.muxerSignalSpacing,inputDataCount * CDefaults.muxerSignalSpacing)
                resizeLayout(maxWidth,maxHeight)
                // update input data input
                arrangeIOLeft(signalLineMarkers, 0, inputDataCount)
                // update input selectors
                arrangeIOBottom(signalLineMarkers, inputDataCount, inputDataCount + inputSelectorCount)
                // update data output
                arrangeIORight(signalLineMarkers,inputDataCount + inputSelectorCount,inputDataCount + inputSelectorCount + outputDataCount)


            }
        }
        // bottom line
        lines[0].updatePosition(getCenter().x, getCenter().y, getCenter().x + maxWidth,getCenter().y)
        // top line
        lines[1].updatePosition(getCenter().x,getCenter().y + maxHeight,
            getCenter().x + maxWidth,getCenter().y + maxHeight)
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
        centerLabelBanner?.updatePosition(getPosition())
        textTitleLabel?.update()
        signalSignalLabelMarker.onEach {
            it.update()
        }

        // output signal color
        val startOutputIndex = inputDataCount + inputSelectorCount
        val endOutputIndex = inputDataCount + inputSelectorCount + outputDataCount
        for (index in startOutputIndex until endOutputIndex){
            signals[index].also { output->
                output.updateColor(if (output.value == SIGNAL_ACTIVE) CDefaults.SIGNAL_ACTIVE_COLOR else CDefaults.GATE_UNSELECTED_COLOR)
            }
        }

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

    fun arrangeIOBottom(dataMarkers: MutableList<CLine>,start:Int, end:Int){
        val range = end - start
        val offsetCenterX = (sprite.width / range) / 2f
        for( (counter, i) in (start  until end).withIndex()){
            val signal = signals[i]
            signal.updatePosition(getCenter().x + counter * CDefaults.muxerSignalSpacing + offsetCenterX,getCenter().y - CDefaults.muxerSignalSpacing)
            dataMarkers[i].updatePosition(signal.getPosition().x, signal.getPosition().y,signal.getPosition().x, signal.getPosition().y + CDefaults.muxerSignalSpacing * 2f)
        }
    }

    fun resizeLayout(layoutWidth: Float, layoutHeight: Float){
        setSize(layoutWidth,layoutHeight)
    }

    override fun contains(entity: CNode): CollectableEntity? {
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

    override fun clone(): CNode {
        return CEncoder(getPosition().x, getPosition().y,rotationDirection, title, font, connection,scene)
    }
}
