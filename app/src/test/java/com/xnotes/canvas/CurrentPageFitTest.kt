package com.xnotes.canvas

import com.xnotes.core.FakeSurfaceFactory
import com.xnotes.core.geometry.Pt
import com.xnotes.core.model.Document
import com.xnotes.core.model.PageMargins
import com.xnotes.ui.theme.Palette
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class CurrentPageFitTest {
    private fun state(count: Int = 3) =
        CanvasState(Document.blank(count), FakeSurfaceFactory(), Palette.DEFAULT).apply {
            viewportW = 1100
            viewportH = 720
            insetLeft = 100.0
            sideMargin = 0.0
            document.pages[1].margins = PageMargins(right = 0.5)
            relayout()
            resetViewToFitWidth()
        }

    private fun CanvasState.assertFit(i: Int) {
        assertEquals(i, currentPageIndex())
        val r = pageRects[i]
        assertEquals(insetLeft + sideMargin * zoom, contentToViewport(Pt(r.left, r.top)).x, 1e-6)
        assertEquals(clearW, (r.w + 2 * sideMargin) * zoom, 1e-6)
    }

    @Test fun followsReadingLineInBothDirectionsWithoutSidewaysDrift() {
        val s = state()
        s.assertFit(0)
        val boundary = s.pageRects[0].bottom
        s.zoomLocked = true
        for (dir in listOf(1, -1)) {
            val y = boundary + dir * 15
            s.scrollBy(800.0, y * s.zoom - s.scrollY - s.viewportH / 2)
            s.assertFit(if (dir > 0) 1 else 0)
            assertEquals(y, s.viewportToContent(Pt(500.0, 360.0)).y, 1e-6)
        }
    }

    @Test fun jumpsResizeAndRelayoutUseTheNewFootprint() {
        val s = state(1000)
        s.goToPage(999)
        s.assertFit(999)
        s.goToPage(1)
        s.assertFit(1)
        s.viewportW = 900
        s.sideMargin = 20.0
        s.relayout()
        s.reflowFitWidthForResize()
        s.assertFit(1)
        s.document.pages[1].margins = PageMargins(left = 0.25)
        s.relayout()
        s.assertFit(1)
        s.resetViewToFitWidth()
        s.assertFit(0)
        s.goToPage(1)
        s.document.pages[1].margins = PageMargins()
        s.relayout()
        s.assertFit(1)
    }

    @Test fun manualZoomOptsOutUntilFitIsRequestedAgain() {
        val s = state()
        s.setZoomAnchored(s.clearCenter(), 1.8)
        s.goToPage(1)
        assertFalse(s.fitWidthActive)
        assertEquals(1.8, s.zoom, 0.0)
        s.fitWidth()
        s.assertFit(1)
    }

    @Test fun shortWideLastPageDoesNotBounceBack() {
        val s = state(2)
        s.document.pages.last().height = 210.0
        s.relayout()
        s.scrollBy(0.0, s.maxScrollY())
        repeat(10) {
            s.clampScroll()
            s.assertFit(1)
        }
    }

    @Test fun snapRestoreAndZoomFloorRespectTheActivePage() {
        val s = state()
        val fit = s.zoom
        s.goToPage(1)
        s.setView(fit, 0.0, 0.0)
        s.assertFit(0)
        s.goToPage(1)
        s.assertFit(1)
        assertEquals(s.zoom, s.snapZoomToFit(s.zoom * 1.01), 1e-9)
        s.minZoom = fit * 1.2
        s.clampZoomToLimits()
        assertFalse(s.fitWidthActive)
        s.fitWidth()
        assertEquals(s.minZoom, s.zoom, 0.0)
        val x = s.scrollX
        s.scrollBy(40.0, 0.0)
        assertEquals(x + 40, s.scrollX, 1e-6)
    }

    @Test fun spreadsStillFitTheWholeColumn() {
        val s = state()
        s.viewingMode = ViewingMode.DOUBLE
        s.relayout()
        s.fitWidth()
        assertEquals(s.clearW / s.contentW, s.zoom, 1e-9)
    }
}
