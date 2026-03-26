package cit;

import java.io.File;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class RemoveRefAndCit1 {
    public static void processFile(String fileLocation) {
        try {
            // Parse the XML file
            File inputFile = new File(fileLocation);
            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(inputFile);
            doc.getDocumentElement().normalize();

            Node wbody = doc.getElementsByTagName("w:body").item(0);
            NodeList wps = doc.getElementsByTagName("w:p");//100

            // Iterate through w:p elements to remove content from "cit" styled elements
            for (int a = 0; a < wps.getLength(); a++) {
            	
                Node WP = wps.item(a);
                System.out.println("enters wp--->"+WP.getTextContent());
              //  if (WP.hasChildNodes()) {
                    NodeList wrs = WP.getChildNodes();
                    for (int j = 0; j < wrs.getLength(); j++) {
                        Node childNode = wrs.item(j);
                        System.out.println("childNode--->"+childNode.getNodeName());
                        if (childNode.getNodeName().equalsIgnoreCase("w:hyperlink")) {
                        	System.out.println(WP.getTextContent());
                            NodeList wrList = childNode.getChildNodes();
                            for (int n = 0; n < wrList.getLength(); n++) {
                                Node wr = wrList.item(n);
                                if (wr.getNodeName().equals("w:r") && wr.hasChildNodes()) {
                                	System.out.println("enters 1");
                                    Node wrPr = wr.getFirstChild();
                                    if (wrPr.getNodeName().equals("w:rPr")) {
                                    	System.out.println("enters 2");
                                        Node wrStyle = wrPr.getFirstChild();
                                        if (wrStyle.getNodeName().equals("w:rStyle")) {
                                        	System.out.println("enters 3");
                                            Element wrstyle = (Element) wrStyle;
                                            String style = wrstyle.getAttribute("w:val").replaceAll("[0-9]", "");
                                            System.out.println("style 1---->"+style);
                                            if (style.equals("cit")) {
                                                NodeList wrChildren = wr.getChildNodes();
                                                for (int k = 0; k < wrChildren.getLength(); k++) {
                                                    Node wrChild = wrChildren.item(k);
                                                    if (wrChild.getNodeName().equals("w:t")) {
                                                        System.out.println("Removing content from: " + wrChild.getTextContent());
                                                        wrChild.setTextContent("");
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
              //  }
            }
           /* for (int a = 0; a < wps.getLength(); a++) {
                Node WP = wps.item(a);
                if (WP.hasChildNodes()) {
                    NodeList wrs = WP.getChildNodes();
                    for (int j = 0; j < wrs.getLength(); j++) {
                        Node wr = wrs.item(j);
                        if (wr.getNodeName().equals("w:r") && wr.hasChildNodes()) {
                            Node wrPr = wr.getFirstChild();
                            if (wrPr.getNodeName().equals("w:rPr")) {
                                Node wrStyle = wrPr.getFirstChild();
                                if (wrStyle.getNodeName().equals("w:rStyle")) {
                                    Element wrstyle = (Element) wrStyle;
                                    String style = wrstyle.getAttribute("w:val").replaceAll("[0-9]", "");
                                    if (style.equals("cit")) {
                                        NodeList wrChildren = wr.getChildNodes();
                                        for (int k = 0; k < wrChildren.getLength(); k++) {
                                            Node wrChild = wrChildren.item(k);
                                            if (wrChild.getNodeName().equals("w:t")) {
                                                System.out.println("Removing content from: " + wrChild.getTextContent());
                                                wrChild.setTextContent("");
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }*/
            /*for (int a = 0; a < wps.getLength(); a++) {
                Node WP = wps.item(a);
                if (WP.hasChildNodes()) {
                    NodeList wrs = WP.getChildNodes();
                    for (int j = 0; j < wrs.getLength(); j++) {
                        Node wr = wrs.item(j);
                        if (wr.getNodeName().equals("w:r") && wr.hasChildNodes()) {
                            NodeList wrChildren = wr.getChildNodes();
                            Node wrPr = null;

                            // Find the <w:rPr> node
                            for (int p = 0; p < wrChildren.getLength(); p++) {
                                Node child = wrChildren.item(p);
                                if (child.getNodeName().equals("w:rPr")) {
                                    wrPr = child;
                                    break;
                                }
                            }

                            if (wrPr != null) {
                                NodeList wrPrChildren = wrPr.getChildNodes();
                                for (int q = 0; q < wrPrChildren.getLength(); q++) {
                                    Node wrStyle = wrPrChildren.item(q);
                                    if (wrStyle.getNodeName().equals("w:rStyle")) {
                                        Element wrstyle = (Element) wrStyle;
                                        String style = wrstyle.getAttribute("w:val").replaceAll("[0-9]", "");
                                        if (style.equals("cit")) {
                                            // Now search for the <w:t> node and replace its text content with "RIK"
                                            for (int k = 0; k < wrChildren.getLength(); k++) {
                                                Node wrChild = wrChildren.item(k);
                                                if (wrChild.getNodeName().equals("w:t") && wrChild.hasChildNodes()) {
                                                    // Get the text node within <w:t> and replace its value with "RIK"
                                                    Node textNode = wrChild.getFirstChild();
                                                    if (textNode.getNodeType() == Node.TEXT_NODE) {
                                                        System.out.println("Replacing content inside <w:t>: " + textNode.getTextContent() + " with 'RIK'");
                                                        textNode.setNodeValue("RIK");  // Replace the text inside <w:t> with "RIK"
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }*/

            

            // Remove "REF" styled elements
            for (int i = wps.getLength() - 1; i >= 0; i--) {
                Node wp = wps.item(i);
                String style = getWPstyle(wp);
                if (style.equals("REF")) {
                    System.out.println("Removing: " + wp.getTextContent());
                    wbody.removeChild(wp);
                }
            }

            // Save the modified XML file
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(inputFile);
            transformer.transform(source, result);

            System.out.println("File processed successfully.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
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

}
