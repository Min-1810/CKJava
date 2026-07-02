package org.example.server.util;

import org.example.shared.model.Customer;
import org.example.shared.model.Product;
import org.w3c.dom.*;
import javax.xml.parsers.*;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.ByteArrayInputStream;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class XmlUtil {

    // ---- PRODUCTS ----

    public static String productsToXml(List<Product> products) throws Exception {
        DocumentBuilder db = DocumentBuilderFactory.newInstance().newDocumentBuilder();
        Document doc = db.newDocument();
        Element root = doc.createElement("products");
        doc.appendChild(root);
        for (Product p : products) {
            Element e = doc.createElement("product");
            addElement(doc, e, "id", String.valueOf(p.getId()));
            addElement(doc, e, "name", p.getName());
            addElement(doc, e, "category", p.getCategory() != null ? p.getCategory() : "");
            addElement(doc, e, "price", p.getPrice().toPlainString());
            addElement(doc, e, "quantity", String.valueOf(p.getQuantity()));
            addElement(doc, e, "description", p.getDescription() != null ? p.getDescription() : "");
            root.appendChild(e);
        }
        return docToString(doc);
    }

    public static List<Product> xmlToProducts(String xml) throws Exception {
        List<Product> list = new ArrayList<>();
        Document doc = parseXml(xml);
        NodeList nodes = doc.getElementsByTagName("product");
        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);
            Product p = new Product();
            p.setName(getText(e, "name"));
            p.setCategory(getText(e, "category"));
            String priceStr = getText(e, "price");
            p.setPrice(priceStr.isBlank() ? BigDecimal.ZERO : new BigDecimal(priceStr));
            String qtyStr = getText(e, "quantity");
            p.setQuantity(qtyStr.isBlank() ? 0 : Integer.parseInt(qtyStr));
            p.setDescription(getText(e, "description"));
            p.setActive(true);
            list.add(p);
        }
        return list;
    }

    // ---- CUSTOMERS ----

    public static String customersToXml(List<Customer> customers) throws Exception {
        DocumentBuilder db = DocumentBuilderFactory.newInstance().newDocumentBuilder();
        Document doc = db.newDocument();
        Element root = doc.createElement("customers");
        doc.appendChild(root);
        for (Customer c : customers) {
            Element e = doc.createElement("customer");
            addElement(doc, e, "id", String.valueOf(c.getId()));
            addElement(doc, e, "name", c.getName());
            addElement(doc, e, "phone", c.getPhone() != null ? c.getPhone() : "");
            addElement(doc, e, "email", c.getEmail() != null ? c.getEmail() : "");
            addElement(doc, e, "address", c.getAddress() != null ? c.getAddress() : "");
            root.appendChild(e);
        }
        return docToString(doc);
    }

    public static List<Customer> xmlToCustomers(String xml) throws Exception {
        List<Customer> list = new ArrayList<>();
        Document doc = parseXml(xml);
        NodeList nodes = doc.getElementsByTagName("customer");
        for (int i = 0; i < nodes.getLength(); i++) {
            Element e = (Element) nodes.item(i);
            Customer c = new Customer();
            c.setName(getText(e, "name"));
            c.setPhone(getText(e, "phone"));
            c.setEmail(getText(e, "email"));
            c.setAddress(getText(e, "address"));
            c.setActive(true);
            list.add(c);
        }
        return list;
    }

    // ---- Helpers ----

    private static void addElement(Document doc, Element parent, String tag, String value) {
        Element el = doc.createElement(tag);
        el.setTextContent(value);
        parent.appendChild(el);
    }

    private static String getText(Element parent, String tag) {
        NodeList nl = parent.getElementsByTagName(tag);
        if (nl.getLength() == 0) return "";
        return nl.item(0).getTextContent().trim();
    }

    private static Document parseXml(String xml) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        DocumentBuilder db = factory.newDocumentBuilder();
        return db.parse(new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8)));
    }

    private static String docToString(Document doc) throws Exception {
        Transformer transformer = TransformerFactory.newInstance().newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
        StringWriter writer = new StringWriter();
        transformer.transform(new DOMSource(doc), new StreamResult(writer));
        return writer.toString();
    }
}
