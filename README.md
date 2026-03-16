# 📁 Composite Pattern — File System Simulation

A Java demonstration of the **Composite** and **Visitor** design patterns modeled as a simple file system where files and folders are treated uniformly and operations are added without modifying the element classes.

---

## 📌 Concept Overview

### Composite Pattern

The **Composite Pattern** is a structural design pattern that lets you compose objects into **tree structures** and then work with those trees as if they were individual objects.

| Term | In This Project |
|------|-----------------|
| **Component** | `FileSystemElement` — the common interface |
| **Leaf** | `File` — a terminal node with no children |
| **Composite** | `Folder` — a node that holds child elements |

A `Folder` can contain both `File` objects and other `Folder` objects, forming a recursive tree — exactly like a real file system.

### Visitor Pattern

The **Visitor Pattern** is a behavioral design pattern that lets you **add new operations** to existing object structures without changing the classes of those objects.

| Term | In This Project |
|------|-----------------|
| **Visitor Interface** | `Visitor` — declares `visit()` for each element type |
| **Concrete Visitors** | `PrintVisitor`, `SizeVisitor` — implement specific operations |
| **Accept Method** | Each element calls `visitor.visit(this)` (double dispatch) |

> **Key Benefit:** You can introduce new operations (e.g. search, export) by adding a new `Visitor` implementation — no need to touch `File` or `Folder`.

---

## 🗂️ Project Structure

```
composite-pattern-file-system/
├── FileSystemElement.java   # Component interface
├── File.java                # Leaf — represents a file with name & size
├── Folder.java              # Composite — holds child FileSystemElements
├── Visitor.java             # Visitor interface
├── PrintVisitor.java        # Prints each element's name
├── SizeVisitor.java         # Accumulates total file sizes
├── Main.java                # Demo entry point
└── README.md
```

---

## 🔑 Main Code Walkthrough

### 1. `FileSystemElement.java` — Component Interface

The root abstraction that unifies files and folders. Every element must accept a `Visitor`.

```java
public interface FileSystemElement {
    void accept(Visitor visitor);
}
```

### 2. `File.java` — Leaf Node

Represents an individual file with a **name** and a **size**. It is a leaf in the composite tree — it has no children.

```java
public class File implements FileSystemElement {

    private String name;
    private int size;

    public File(String name, int size) {
        this.name = name;
        this.size = size;
    }

    public int getSize() {
        return size;
    }

    public String getName() {
        return name;
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);   // double-dispatch to the visitor
    }
}
```

### 3. `Folder.java` — Composite Node

A folder holds a **list of children** (`FileSystemElement` instances — either files or sub-folders). When it accepts a visitor, it first visits itself and then **recursively** delegates to every child.

```java
import java.util.ArrayList;
import java.util.List;

public class Folder implements FileSystemElement {

    private String name;
    private List<FileSystemElement> children = new ArrayList<>();

    public Folder(String name) {
        this.name = name;
    }

    public void add(FileSystemElement element) {
        children.add(element);
    }

    public List<FileSystemElement> getChildren() {
        return children;
    }

    public String getName() {
        return name;
    }

    @Override
    public void accept(Visitor visitor) {
        visitor.visit(this);            // visit the folder itself

        for (FileSystemElement element : children) {
            element.accept(visitor);    // recursively visit children
        }
    }
}
```

### 4. `Visitor.java` — Visitor Interface

Declares overloaded `visit()` methods — one per element type. This enables **double dispatch**: the correct method is called based on both the visitor type *and* the element type.

```java
public interface Visitor {
    void visit(File file);
    void visit(Folder folder);
}
```

### 5. `PrintVisitor.java` — Concrete Visitor (Print)

Walks the tree and **prints the name** of every file and folder.

```java
public class PrintVisitor implements Visitor {

    @Override
    public void visit(File file) {
        System.out.println("File: " + file.getName());
    }

    @Override
    public void visit(Folder folder) {
        System.out.println("Folder: " + folder.getName());
    }
}
```

### 6. `SizeVisitor.java` — Concrete Visitor (Size)

Walks the tree and **accumulates the total size** of all files. Folders themselves don't contribute a size, so their `visit()` is intentionally empty.

```java
public class SizeVisitor implements Visitor {

    private int totalSize = 0;

    @Override
    public void visit(File file) {
        totalSize += file.getSize();
    }

    @Override
    public void visit(Folder folder) {
        // folders have no intrinsic size
    }

    public int getTotalSize() {
        return totalSize;
    }
}
```

### 7. `Main.java` — Putting It All Together

Builds a sample file-system tree and runs both visitors.

```java
public class Main {

    public static void main(String[] args) {

        Folder root = new Folder("root");

        File file1 = new File("file1.txt", 100);
        File file2 = new File("file2.txt", 200);

        Folder subFolder = new Folder("docs");
        subFolder.add(new File("doc1.pdf", 300));

        root.add(file1);
        root.add(file2);
        root.add(subFolder);

        PrintVisitor printVisitor = new PrintVisitor();
        root.accept(printVisitor);

        SizeVisitor sizeVisitor = new SizeVisitor();
        root.accept(sizeVisitor);

        System.out.println("Total size: " + sizeVisitor.getTotalSize());
    }
}
```

**Tree built by `Main`:**

```
root/
├── file1.txt   (100)
├── file2.txt   (200)
└── docs/
    └── doc1.pdf (300)
```

---

## ▶️ Expected Output

```
Folder: root
File: file1.txt
File: file2.txt
Folder: docs
File: doc1.pdf
Total size: 600
```

---

## 🧩 Class Diagram

```
        «interface»
    FileSystemElement
    ─────────────────
    + accept(Visitor)
          ▲
          │ implements
    ┌─────┴──────┐
    │            │
  File        Folder
  ─────       ──────────────────────
  - name      - name
  - size      - children: List<FSE>
  + getName() + getName()
  + getSize() + add(FSE)
  + accept()  + getChildren()
              + accept()   ──► iterates children


        «interface»
         Visitor
    ─────────────────
    + visit(File)
    + visit(Folder)
          ▲
          │ implements
    ┌─────┴──────┐
    │            │
PrintVisitor  SizeVisitor
```

---

## 💡 Design Highlights

| Principle | How It's Applied |
|-----------|-----------------|
| **Open/Closed** | New operations are added via new `Visitor` implementations — existing element classes stay untouched. |
| **Single Responsibility** | Each visitor encapsulates exactly one operation (print, size). |
| **Uniform Treatment** | Client code calls `accept()` on any `FileSystemElement` without knowing whether it's a `File` or `Folder`. |
| **Double Dispatch** | `accept()` + overloaded `visit()` ensures the right method runs for each concrete element type. |

---

## 🚀 How to Run

```bash
# Compile all Java files
javac *.java

# Run the demo
java Main
```

---
