package dev.dualnet.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import org.w3c.dom.Node
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.math.pow

class UiPolishResourcesTest {
    private val android = "http://schemas.android.com/apk/res/android"

    private fun resource(path: String): Element {
        val file = listOf(File("src/main/res/$path"), File("app/src/main/res/$path"))
            .first { it.isFile }
        return DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = true
        }.newDocumentBuilder().parse(file).documentElement
    }

    private fun elements(root: Element): List<Element> {
        val nodes = root.getElementsByTagName("*")
        return (0 until nodes.length).map { nodes.item(it) as Element }
    }

    private fun Element.android(name: String): String = getAttributeNS(android, name)

    private fun pathOf(element: Element): List<Int> {
        val path = mutableListOf<Int>()
        var node: Node = element
        while (node.parentNode is Element) {
            val parent = node.parentNode
            val children = parent.childNodes
            val siblings = (0 until children.length).map { children.item(it) }
                .filter { it.nodeType == Node.ELEMENT_NODE }
            path += siblings.indexOf(node)
            node = parent
        }
        return path.reversed()
    }

    @Test fun controlPositionsAndDimensionsStayUnchanged() {
        val expected = linkedMapOf(
            "cancelButton" to Triple(listOf(2, 0, 0, 0, 7, 0), listOf("0dp", "52dp", "1", ""), listOf("0dp", "52dp")),
            "shareButton" to Triple(listOf(2, 0, 0, 0, 7, 1), listOf("0dp", "52dp", "1", "8dp"), listOf("0dp", "52dp")),
            "startButton" to Triple(listOf(2, 0, 0, 0, 7, 2), listOf("0dp", "52dp", "1.3", "8dp"), listOf("0dp", "52dp")),
            "refreshNetworksButton" to Triple(listOf(2, 1, 0, 0, 2), listOf("wrap_content", "48dp", "", ""), listOf("", "48dp")),
            "maxPeersButton" to Triple(listOf(2, 2, 0, 1, 6, 1), listOf("wrap_content", "48dp", "", ""), listOf("", "48dp")),
            "tabDownload" to Triple(listOf(4, 0), listOf("0dp", "match_parent", "1", ""), listOf("", "")),
            "tabNetworks" to Triple(listOf(4, 1), listOf("0dp", "match_parent", "1", ""), listOf("", "")),
            "tabSettings" to Triple(listOf(4, 2), listOf("0dp", "match_parent", "1", ""), listOf("", "")),
        )
        val controls = elements(resource("layout/activity_main.xml"))
            .filter { it.android("id").substringAfterLast("/") in expected }
        assertEquals(expected.keys.toList(), controls.map { it.android("id").substringAfterLast("/") })
        controls.forEach { view ->
            val id = view.android("id").substringAfterLast("/")
            val (path, layout, minimum) = expected.getValue(id)
            assertEquals(id, path, pathOf(view))
            assertEquals(id, layout, listOf("layout_width", "layout_height", "layout_weight", "layout_marginStart").map { view.android(it) })
            assertEquals(id, if (id == "maxPeersButton") "4dp" else "", view.android("layout_marginTop"))
            assertEquals(id, minimum, listOf("minWidth", "minHeight").map { view.android(it) })
        }
    }

    @Test fun focusedInputHasThemeAwareOutline() {
        val input = resource("drawable/bg_input.xml")
        assertEquals("selector", input.tagName)
        val focused = elements(input).first { it.tagName == "item" && it.android("state_focused") == "true" }
        val stroke = elements(focused).first { it.tagName == "stroke" }
        assertEquals("?attr/dn_accent", stroke.android("color"))
    }

    @Test fun navigationAndButtonsHaveThemeAwareTouchFeedback() {
        val views = elements(resource("layout/activity_main.xml"))
        listOf("tabDownload", "tabNetworks", "tabSettings").forEach { id ->
            val tab = views.first { it.android("id") == "@+id/$id" }
            assertEquals("?android:attr/selectableItemBackground", tab.android("background"))
        }
        listOf("bg_button_primary", "bg_button_secondary", "bg_button_danger").forEach { name ->
            val button = resource("drawable/$name.xml")
            assertEquals("ripple", button.tagName)
            assertEquals("?android:attr/colorControlHighlight", button.android("color"))
        }
    }

    @Test fun torrentNetworkSplitIsIdentifiedAsAnEstimate() {
        val labels = elements(resource("layout/activity_main.xml")).map { it.android("text") }
        assertTrue(labels.contains("PER NETWORK · TORRENT ESTIMATES"))
    }

    @Test fun textRemainsReadableAcrossThemes() {
        val colors = elements(resource("values/colors.xml"))
            .filter { it.tagName == "color" }
            .associate { it.getAttribute("name") to it.textContent.trim() }
        val themes = listOf(
            listOf("bg_secondary", "text_primary", "text_secondary", "text_tertiary"),
            listOf("bg_secondary_amoled", "text_primary", "text_secondary", "text_tertiary"),
            listOf("bg_secondary_light", "text_primary_light", "text_secondary_light", "text_tertiary_light"),
        )
        fun luminance(name: String): Double {
            val hex = colors.getValue(name).removePrefix("#")
            val channels = (0..4 step 2).map { hex.substring(it, it + 2).toInt(16) / 255.0 }
            return channels.map { if (it <= 0.04045) it / 12.92 else ((it + 0.055) / 1.055).pow(2.4) }
                .zip(listOf(0.2126, 0.7152, 0.0722)).sumOf { (channel, weight) -> channel * weight }
        }
        themes.forEach { (background, primary, secondary, tertiary) ->
            listOf(primary, secondary, tertiary).forEach { foreground ->
                val a = luminance(background)
                val b = luminance(foreground)
                val contrast = (maxOf(a, b) + 0.05) / (minOf(a, b) + 0.05)
                assertTrue("$foreground on $background: $contrast", contrast >= 4.5)
            }
        }
    }
}
