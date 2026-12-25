"""Check the real Android accessibility tree, allowing theme-specific button casing."""
from xml.etree import ElementTree

root = ElementTree.parse("window.xml")
nodes = [node.attrib for node in root.iter("node")]
labels = [(node["class"], node["text"]) for node in nodes]
print(labels)
assert any(n["package"] == "by.bru.pairs.unofficial" and n["class"] == "android.widget.EditText" for n in nodes)
assert any(cls == "android.widget.Button" and text.casefold() == "найти группу" for cls, text in labels)
