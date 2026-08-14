package org.javacs;

import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

import java.io.StringReader;
import javax.xml.XMLConstants;
import org.junit.Test;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

public class MarkdownHelperTest {
    @Test
    public void formatSimpleTags() {
        assertThat(MarkdownHelper.asMarkdown("<i>foo</i>"), equalTo("*foo*"));
        assertThat(MarkdownHelper.asMarkdown("<b>foo</b>"), equalTo("**foo**"));
        assertThat(MarkdownHelper.asMarkdown("<pre>foo</pre>"), equalTo("`foo`"));
        assertThat(MarkdownHelper.asMarkdown("<code>foo</code>"), equalTo("`foo`"));
        assertThat(MarkdownHelper.asMarkdown("{@code foo}"), equalTo("`foo`"));
        assertThat(
                MarkdownHelper.asMarkdown("<a href=\"#bar\">foo</a>"),
                equalTo("foo")); // TODO it would be nice if this converted to a link
    }

    @Test
    public void formatMultipleTags() {
        assertThat(MarkdownHelper.asMarkdown("<code>foo</code> <code>bar</code>"), equalTo("`foo` `bar`"));
        assertThat(MarkdownHelper.asMarkdown("{@code foo} {@code bar}"), equalTo("`foo` `bar`"));
    }

    @Test
    public void rejectExternalEntities() throws Exception {
        var xml = "<!DOCTYPE wrapper [<!ENTITY entity SYSTEM \"file:///not-a-real-file\">]><wrapper>&entity;</wrapper>";
        var builder = MarkdownHelper.secureDocumentBuilderFactory().newDocumentBuilder();

        try {
            builder.parse(new InputSource(new StringReader(xml)));
            fail("Expected parser to reject external entities");
        } catch (SAXException expected) {
        }
    }

    @Test
    public void transformerBlocksExternalResources() throws Exception {
        var factory = MarkdownHelper.secureTransformerFactory();
        assertThat(factory.getAttribute(XMLConstants.ACCESS_EXTERNAL_DTD), equalTo(""));
        assertThat(factory.getAttribute(XMLConstants.ACCESS_EXTERNAL_STYLESHEET), equalTo(""));
    }
}
