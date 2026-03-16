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
        visitor.visit(this);

        for (FileSystemElement element : children) {
            element.accept(visitor);
        }
    }

}
