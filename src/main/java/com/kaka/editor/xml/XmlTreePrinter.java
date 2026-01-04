package com.kaka.editor.xml;

import java.util.List;

public class XmlTreePrinter {

    public void print(XmlNode node, String prefix, boolean isLast) {
        System.out.print(prefix);
        System.out.print(isLast ? "└── " : "├── ");
        System.out.println(formatNode(node));

        List<XmlNode> children = node.getChildren();
        for (int i = 0; i < children.size(); i++) {
            boolean last = (i == children.size() - 1);
            print(
                children.get(i),
                prefix + (isLast ? "    " : "│   "),
                last
            );
        }

        if (!node.getText().isEmpty()) {
            System.out.print(prefix);
            System.out.print(isLast ? "    " : "│   ");
            System.out.println("└── \"" + node.getText() + "\"");
        }
    }

    private String formatNode(XmlNode node) {
        return node.getTag() + " [id=\"" + node.getId() + "\"]";
    }
}
