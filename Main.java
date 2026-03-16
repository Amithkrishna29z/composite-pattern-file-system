public class Main {

    public static void main(String[] args) {
        
        Folder root = new Folder("root");

        File file1=new File("file1.txt", 100);
        File file2=new File("file2.txt", 200);

        Folder subFolder = new Folder("docs");
        subFolder.add(new File("doc1.pdf",300));

        root.add(file1);
        root.add(file2);
        root.add(subFolder);

        PrintVisitor printVisitor=new PrintVisitor();
        root.accept(printVisitor);

        SizeVisitor sizeVisitor=new SizeVisitor();
        root.accept(sizeVisitor);

        System.out.println("Total size: "+sizeVisitor.getTotalSize());
    }
}