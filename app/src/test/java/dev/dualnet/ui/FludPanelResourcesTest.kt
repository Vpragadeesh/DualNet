package dev.dualnet.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class FludPanelResourcesTest {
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

    @Test fun panelSitsInFileCardBetweenHeaderAndUrlInput() {
        val views = elements(resource("layout/activity_main.xml"))
        val ids = views.map { it.android("id").substringAfterLast("/") }
        assertTrue("fludPanelRoot" in ids && "fludTabScroll" in ids && "fludTabRow" in ids && "fludPanelBody" in ids)
        assertTrue(ids.indexOf("fileNameText") < ids.indexOf("fludPanelRoot"))
        assertTrue(ids.indexOf("fludPanelRoot") < ids.indexOf("urlInput"))
        val root = views.first { it.android("id") == "@+id/fludPanelRoot" }
        assertEquals("gone", root.android("visibility"))
        val tabRow = views.first { it.android("id") == "@+id/fludTabRow" }
        assertEquals("HorizontalScrollView", (tabRow.parentNode as Element).tagName)
    }
}
