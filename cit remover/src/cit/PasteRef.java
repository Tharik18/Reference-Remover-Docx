package cit;

import org.w3c.dom.*;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;

public class PasteRef {
	public static void processFiles(String originalFilePath, String modifiedFilePath) {
        try {
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();

            Document originalDoc = dBuilder.parse(new File(originalFilePath));
            Document modifiedDoc = dBuilder.parse(new File(modifiedFilePath));

            originalDoc.getDocumentElement().normalize();
            modifiedDoc.getDocumentElement().normalize();
        
     
            // Process 'REF' elements
            Node modifiedBody = modifiedDoc.getElementsByTagName("w:body").item(0);
            Node modifiedhyper = modifiedDoc.getElementsByTagName("w:hyperlink").item(0);
            NodeList originalParagraphs = originalDoc.getElementsByTagName("w:p");

         // Process 'REF' elements and append after <w:p> with <w:pStyle w:val="EH">
           
         // Process 'REF' elements and append after <w:p> with <w:pStyle w:val="EH" and <w:t>References</w:t>
          
            NodeList modifiedParagraphs = modifiedDoc.getElementsByTagName("w:p");
            Node targetParagraph = null;

            // Find the <w:p> node containing <w:pStyle w:val="EH" and <w:t>References</w:t>
            for (int i = 0; i < modifiedParagraphs.getLength(); i++) {
                Node modifiedParagraph = modifiedParagraphs.item(i);

                // Check for the <w:pStyle w:val="EH"> child element
                NodeList paragraphChildren = modifiedParagraph.getChildNodes();
                boolean hasStyle = false;
                boolean hasReferencesText = false;

                for (int j = 0; j < paragraphChildren.getLength(); j++) {
                    Node child = paragraphChildren.item(j);
                    
                    // Check if the paragraph contains <w:pStyle w:val="EH">
                    if (child.getNodeName().equals("w:pPr")) {
                        NodeList pPrChildren = child.getChildNodes();
                        for (int k = 0; k < pPrChildren.getLength(); k++) {
                            if (pPrChildren.item(k).getNodeName().equals("w:pStyle") &&
                                pPrChildren.item(k).getAttributes().getNamedItem("w:val").getNodeValue().equals("EH")) {
                                hasStyle = true;
                            }
                        }
                    }

                    // Check if the paragraph contains <w:t>References</w:t>
                    if (child.getNodeName().equals("w:r")) {
                        NodeList rChildren = child.getChildNodes();
                        for (int k = 0; k < rChildren.getLength(); k++) {
                            if (rChildren.item(k).getNodeName().equals("w:t") &&
                                rChildren.item(k).getTextContent().equals("References")||
                            rChildren.item(k).getTextContent().equals("Bibliography")){
                                hasReferencesText = true;
                            }
                        }
                    }
                }

                // If both conditions are satisfied, this is the target paragraph
                if (hasStyle && hasReferencesText) {
                    targetParagraph = modifiedParagraph;
                    break;
                }
            }

            // If the target paragraph is found, append 'REF' elements after it
            if (targetParagraph != null) {
                Node nextSibling = targetParagraph.getNextSibling();
                
                for (int i = 0; i < originalParagraphs.getLength(); i++) {
                    Node originalParagraph = originalParagraphs.item(i);
                    String style = getWPstyle(originalParagraph);
                    
                    if (style.equals("REF")) {
                        Node importedNode = modifiedDoc.importNode(originalParagraph, true);
                        
                        if (nextSibling != null) {
                            modifiedBody.insertBefore(importedNode, nextSibling);  // Insert before the next sibling
                        } else {
                            modifiedBody.appendChild(importedNode);  // Append at the end if no next sibling
                        }
                    }
                }
            }


            // Process 'hyperlink' elements
            NodeList originalHyperlinks = originalDoc.getElementsByTagName("w:hyperlink");
            NodeList modifiedHyperlinks = modifiedDoc.getElementsByTagName("w:hyperlink");

            for (int i = 0; i < originalHyperlinks.getLength(); i++) {
                Node originalHyperlink = originalHyperlinks.item(i);
               String hyperlinkInfo = getHyperlinkInfo(originalHyperlink);
                System.out.println("Hyperlink Info: " + hyperlinkInfo);
                
                // Append the hyperlink to the modified document
                Node importedHyperlink = modifiedDoc.importNode(originalHyperlink, true);
               
                if (i < modifiedHyperlinks.getLength()) {
                    Node modifiedHyperlink = modifiedHyperlinks.item(i);
                    // Replace or append the hyperlink in the modified document
                    modifiedHyperlink.getParentNode().replaceChild(importedHyperlink, modifiedHyperlink);
                } else {
                    // If there's no matching hyperlink, append it to the body
                    modifiedhyper.appendChild(importedHyperlink);
                }
            }
            	
       	
            

            String updatedFile = modifiedFilePath.replace("_processed.xml", "_Updated.xml");
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            DOMSource source = new DOMSource(modifiedDoc);
            StreamResult result = new StreamResult(new File(updatedFile));
            transformer.transform(source, result);

            System.out.println("Updated file saved as: " + updatedFile);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Method to extract 'REF' style
    private static String getWPstyle(Node wp) {
        String style = "";
        NodeList wrs = wp.getChildNodes();
        for (int i = 0; i < wrs.getLength(); i++) {
            Node wpPr = wrs.item(i);
            if (wpPr.getNodeName().equals("w:pPr")) {
                NodeList wpPrChilds = wpPr.getChildNodes();
                for (int j = 0; j < wpPrChilds.getLength(); j++) {
                    Node wpStyle = wpPrChilds.item(j);
                    if (wpStyle.getNodeName().equals("w:pStyle")) {
                        Element wpstyle = (Element) wpStyle;
                        style = wpstyle.getAttribute("w:val");
                    }
                }
            }
        }
        return style;
    }
 // Method to extract 'hyperlink' information
    private static String getHyperlinkInfo(Node hyperlink) {
        String anchor = "";
        String tooltip = "";
        String style = "";
        String textContent = "";

        if (hyperlink.getNodeName().equals("w:hyperlink")) {
            // Extract 'anchor' and 'tooltip' attributes from the hyperlink
            Element hyperlinkElement = (Element) hyperlink;
            anchor = hyperlinkElement.getAttribute("w:anchor");
            tooltip = hyperlinkElement.getAttribute("w:tooltip");

            // Traverse child nodes to find <w:r>, <w:rPr>, <w:rStyle>, and <w:t>
            NodeList childNodes = hyperlink.getChildNodes();
            for (int i = 0; i < childNodes.getLength(); i++) {
                Node childNode = childNodes.item(i);
                if (childNode.getNodeName().equals("w:r")) {
                    NodeList rChildren = childNode.getChildNodes();
                    for (int j = 0; j < rChildren.getLength(); j++) {
                        Node rChild = rChildren.item(j);

                        // Check for <w:rPr> and extract <w:rStyle>
                        if (rChild.getNodeName().equals("w:rPr")) {
                            NodeList rPrChildren = rChild.getChildNodes();
                            for (int k = 0; k < rPrChildren.getLength(); k++) {
                                Node rStyleNode = rPrChildren.item(k);
                                if (rStyleNode.getNodeName().equals("w:rStyle")) {
                                    Element rStyleElement = (Element) rStyleNode;
                                    style = rStyleElement.getAttribute("w:val");
                                }
                            }
                        }

                        // Check for <w:t> to extract text content
                        if (rChild.getNodeName().equals("w:t")) {
                            textContent = rChild.getTextContent();
                        }
                    }
                }
            }
        }

        // Format and return the information extracted
        return String.format("Anchor: %s, Tooltip: %s, Style: %s, Text: %s", anchor, tooltip, style, textContent);
    }



}

