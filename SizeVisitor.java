public class SizeVisitor implements Visitor {

    private int totalSize=0;

    @Override
    public void visit(File file) {
        totalSize+=file.getSize();
    }

    @Override
    public void visit(Folder folder) {

    }

    public int getTotalSize() {
        return totalSize;
    }
    
}
