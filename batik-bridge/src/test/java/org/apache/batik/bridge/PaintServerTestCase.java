/*

   Licensed to the Apache Software Foundation (ASF) under one or more
   contributor license agreements.  See the NOTICE file distributed with
   this work for additional information regarding copyright ownership.
   The ASF licenses this file to You under the Apache License, Version 2.0
   (the "License"); you may not use this file except in compliance with
   the License.  You may obtain a copy of the License at

       http://www.apache.org/licenses/LICENSE-2.0

   Unless required by applicable law or agreed to in writing, software
   distributed under the License is distributed on an "AS IS" BASIS,
   WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
   See the License for the specific language governing permissions and
   limitations under the License.

 */
package org.apache.batik.bridge;

import java.awt.Color;
import java.awt.Paint;
import java.awt.geom.Point2D;
import java.io.StringReader;

import org.apache.batik.anim.dom.SAXSVGDocumentFactory;
import org.apache.batik.gvt.GraphicsNode;
import org.apache.batik.util.XMLResourceDescriptor;
import org.junit.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

public class PaintServerTestCase {

    private static final Color TRANSPARENT = new Color(0, 0, 0, 0);
    private static final Point2D CENTER = new Point2D.Double(5, 5);

    private BridgeContext ctx;
    private GraphicsNode root;
    private Element rect;

    @Test
    public void testTransparentAttribute() throws Exception {
        build("fill='transparent' stroke='transparent'");
        assertEquals(TRANSPARENT, fill());
        assertEquals(TRANSPARENT, stroke());
    }

    @Test
    public void testTransparentStyle() throws Exception {
        build("style='fill:Transparent;stroke:TRANSPARENT'");
        assertEquals(TRANSPARENT, fill());
        assertEquals(TRANSPARENT, stroke());
    }

    @Test
    public void testTransparentIgnoresOpacity() throws Exception {
        build("fill='transparent' fill-opacity='0.5'");
        assertEquals(TRANSPARENT, fill());
    }

    @Test
    public void testTransparentFallback() throws Exception {
        build("fill='url(#missing) transparent'");
        assertEquals(TRANSPARENT, fill());
    }

    @Test
    public void testTransparentReceivesPointerEvents() throws Exception {
        build("fill='transparent'");
        assertNotNull(root.nodeHitAt(CENTER));
    }

    @Test
    public void testNone() throws Exception {
        build("fill='none'");
        assertNull(fill());
        assertNull(root.nodeHitAt(CENTER));
        build("fill='url(#missing) none'");
        assertNull(fill());
    }

    private Paint fill() {
        return PaintServer.convertFillPaint(rect, null, ctx);
    }

    private Paint stroke() {
        return PaintServer.convertStrokePaint(rect, null, ctx);
    }

    private void build(String attributes) throws Exception {
        String svg = "<svg xmlns='http://www.w3.org/2000/svg' width='10' height='10'>"
                + "<rect id='r' width='10' height='10' " + attributes + "/></svg>";
        SAXSVGDocumentFactory f = new SAXSVGDocumentFactory(XMLResourceDescriptor.getXMLParserClassName());
        Document doc = f.createDocument("file:///test.svg", new StringReader(svg));
        ctx = new BridgeContext(new UserAgentAdapter());
        root = new GVTBuilder().build(ctx, doc);
        rect = doc.getElementById("r");
    }
}
