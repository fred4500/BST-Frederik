import java.util.Scanner;
import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;

public class BST<E extends Comparable<E>/*, T extends Treeable<E>*/>
{
    private Treeable<E> rootNode;
    //constructor: Null tree
    public BST()
    {
        rootNode = null;
    }

    //constructor: Root node constructed with value i
    public BST(E val) 
    {
        rootNode = new BstNode(val); 
        
        //NOTE:  Really we should not be using the specific BSTNode class here.
        //Instead, we could accept a NODE Type as a generic parameter.  Then, we could
        //use the generic parameter to get an instance of that class - but this might
        //require some extra coding to accomplish.
    }

    public BST (String filename) throws FileNotFoundException, NumberFormatException
    {
        Scanner myFile= new Scanner(new File(filename));
        while (myFile.hasNextLine())
        {
            String line = myFile.nextLine();
            E value = (E)(Integer)(Integer.parseInt(line));
            addNode(value); //add node will set the root node value if necessary
        }  
        myFile.close();        
    }

    //adds a new Node with value i to the BST.  maintains correct value for levels
    //Note - this could be rewritten as a recursive method instead of an iterative method.
    public void addNode(E item)
    {
        Treeable<E> currentNode = rootNode;
        if (currentNode == null)
        {
            rootNode = new BstNode(item);
            //NOTE:  Really we should not be using the specific BSTNode class here.
            //Instead, we could accept a NODE Type as a generic parameter.  Then, we could
            //use the generic parameter to get an instance of that class - but this might
            //require some extra coding to accomplish and is beyond the scope of this course.
            return;
        }

        boolean finished = false;
        do
        {
            if(item.compareTo(currentNode.getValue()) > 0)
            { //look down the right branch
                if(currentNode.getRight() == null)
                { //create a new node referenced with currentNode.rightNode
                    currentNode.setRight(new BstNode(item));
                    finished = true;
                }
                else { //keep looking right
                    currentNode = currentNode.getRight();
                    }
            }
            else if (item.compareTo(currentNode.getValue()) < 0)
            { //look down the left branch
                if(currentNode.getLeft() == null)
                { //create a new node referenced with currentNode.leftNode
                    currentNode.setLeft(new BstNode(item));
                    finished = true;
                }
                else { //keep looking left
                    currentNode = currentNode.getLeft();
                    }
            }
            else throw new IllegalArgumentException(item + " is alreaady in the BST and cannot be added.");
        }while(!finished);
    }

    // mutator method - removes the node with value i, if it exists
    // recalculates levels
    public void removeNode(E item)
    {
       Treeable<E> node = findNode(item);
       if(node == null){
           throw new IllegalArgumentException(item + " not in the list");
       }
       if(node.equals(rootNode)){
           rootNode = null;
           return;
       }
       if(node.getLeft() == null && node.getRight() == null){
           Treeable<E> parrent = parentOf(node);
           if(parrent.getValue().compareTo(item) < 0){
               parrent.setRight(null);
           }
           else{
               parrent.setLeft(null);
           }
           return;
       }
       if(node.getRight() != null && node.getLeft() != null) {
           Treeable<E> min = minValueFrom(node.getRight());
               removeNode(min.getValue());
           node.setValue(min.getValue());
           return;
       }
        Treeable<E> parrent = parentOf(node);
        if(parrent.getValue().compareTo(item) < 0){
            if(node.getRight() != null){
                parrent.setRight(node.getRight());
            }
            else{
                parrent.setRight(node.getLeft());
            }
        }
        else{
            if(node.getRight() != null){
                parrent.setLeft(node.getRight());
            }
            else{
                parrent.setLeft(node.getLeft());
            }
        }
    }
    //returns parent BstNode of given BstNode.
    private Treeable<E> parentOf(Treeable<E> child)
    {
        Treeable<E> currentNode = rootNode;
        Treeable<E> parent = null;
        while(currentNode != null)
        {
            if(child.getValue().equals(currentNode.getValue()))
                return parent; 
            else if(child.getValue().compareTo(currentNode.getValue()) > 0)
            {
                parent = currentNode;
                currentNode = currentNode.getRight();
            }
            else if(child.getValue().compareTo(currentNode.getValue()) < 0)
            {
                parent = currentNode;
                currentNode = currentNode.getLeft();
            }
        }
        return null;
    }

    private int heightFrom(Treeable<E> node){
        if(node.getLeft() == null && node.getRight() == null){
            return 1;
        }

        if(node.getLeft() == null){
            return 1+ heightFrom(node.getRight());
        }

        if(node.getRight() == null){
            return 1 + heightFrom(node.getLeft());
        }

        int heightLeft = heightFrom(node.getLeft());
        int heightRight = heightFrom(node.getRight());
        if(heightLeft > heightRight){
            return 1+ heightLeft;
        }
        return 1+ heightRight;
    }
    
    public int height() {
        if(rootNode == null){
            return 0;
        }
        return heightFrom(rootNode);
    }

    public int calculateLevels()
    {
        return calculateLevelsFrom(rootNode);
    }

    private int calculateLevelsFrom(Treeable<E> currentNode)
    {
        if (currentNode == null)
            return 0;
        else
        {
            int leftLevels = calculateLevelsFrom(currentNode.getLeft());
            int rightLevels = calculateLevelsFrom(currentNode.getRight());

            if (leftLevels > rightLevels)
                return 1 + leftLevels;
            else
                return 1 + rightLevels;
        }       
    }

    public ArrayList<E> inOrderList()
    {
        ArrayList<E> listOfNodes = new ArrayList<E>();
        inOrderList(rootNode, listOfNodes);
        return listOfNodes;
    }

    private void inOrderList(Treeable<E> start, List<E> listOfNodes)
    {
        if(start == null){
            return;
        }
        inOrderList(start.getLeft(), listOfNodes);
        listOfNodes.add(start.getValue());
        inOrderList(start.getRight(), listOfNodes);
    }

    public ArrayList<E> preOrderList()
    {
        ArrayList<E> listOfNodes = new ArrayList<E>();
        preOrderList(rootNode, listOfNodes);
        return listOfNodes;
    }

    private void preOrderList(Treeable<E> start, ArrayList<E> listOfNodes)
    {
        if(start == null){
            return;
        }
        listOfNodes.add(start.getValue());
        preOrderList(start.getLeft(), listOfNodes);
        preOrderList(start.getRight(), listOfNodes);
    }

    public ArrayList<E> postOrderList()
    {
        ArrayList<E> listOfNodes = new ArrayList<E>();
        postOrderList(rootNode, listOfNodes);
        return listOfNodes;

    }

    private void postOrderList(Treeable<E> start, ArrayList<E> listOfNodes)
    {
        if(start == null){
            return;
        }
        postOrderList(start.getLeft(), listOfNodes);
        postOrderList(start.getRight(), listOfNodes);
        listOfNodes.add(start.getValue());
    }

    public ArrayList<E> levelOrderList()
    {
        ArrayList<E> levelOrder = new ArrayList<E>();

        int levels = calculateLevels();
        for (int i=0; i<levels; i++)
        {
            addLevelToLevelOrderList(levelOrder, rootNode, i); 
        }
        return levelOrder;
    }

    private void addLevelToLevelOrderList(ArrayList<E> levelOrder, Treeable start, int distanceToGo)
    {
        if (start == null)
        {
            for(int i=0; i<Math.pow(2,distanceToGo); i++)
                levelOrder.add(null);
        }
        else if (distanceToGo == 0) 
            levelOrder.add((E)(start.getValue()));
        else if (distanceToGo > 0) 
        { 
            addLevelToLevelOrderList(levelOrder, start.getLeft(), distanceToGo-1); 
            addLevelToLevelOrderList(levelOrder, start.getRight(), distanceToGo-1);
        } 
    }

    // Prints level order of tree, one level per line, with appropriate spacing between nodes on a level
    public void printLevelOrder() 
    {  
        ArrayList<E> levelOrderList = levelOrderList();
        for (int level=0; level<calculateLevels(); level++)
        {
            String spacing = spaces(level);
            for(int nodePos = (int)Math.pow(2,level); nodePos < (int)Math.pow(2,level+1); nodePos++)
            {
                E value = levelOrderList.get(nodePos-1);
                String text;
                if (value == null)
                    text = "----";
                else
                    text = value + "";
                System.out.print(spacing + String.format("%4s",text) + spacing);
            }
            System.out.println();
        }
    } 
    
    //private method returns a String with num spaces
    private String spaces(int level)
    {
        int num = ((int)Math.round(Math.pow(2,calculateLevels()-level)*4-3))/2;
        String spaceOutputString = "";
        for(int i=0; i < num; i++)
            spaceOutputString += " ";
        return spaceOutputString;
    }

    public void traverseAndPrint()
    {
        traverseAndPrint(rootNode);
    }

    public void traverseAndPrint(Treeable currentNode )
    {
        System.out.print("data = " + currentNode.getValue());

        if(currentNode.getLeft() == null)
        {
            System.out.print("left = null");
        }
        else
        {
            System.out.print("left = " + (currentNode.getLeft()).getValue());
        }
        if(currentNode.getRight() == null)
        {
            System.out.print("right = null");
        }
        else
        {
            System.out.print("right =" + (currentNode.getRight()).getValue());
        }
        System.out.println("");
        if(currentNode.getLeft() != null)
            traverseAndPrint(currentNode.getLeft());

        if(currentNode.getRight() != null)
            traverseAndPrint(currentNode.getRight());
    }
    
    public boolean isBalanced(){
        return isBalanced(rootNode);
    }

    private boolean isBalanced(Treeable currentNode){
        if(currentNode == null){
            return true;
        }
        else if(Math.abs(calculateLevelsFrom(currentNode.getLeft()) - calculateLevelsFrom(currentNode.getRight()))>1){
            return false;
        }
        else{
            return (isBalanced(currentNode.getLeft()) && isBalanced(currentNode.getRight()));
        }
    }
    //returns true if given element is found
    public boolean contains(E i)
    {
        return findNode(i) != null;
    }

    public Treeable<E> findNodeFrom(Treeable<E> node, E item){
        if(node == null){
            return null;
        }
        if(node.getValue().equals(item)){
            return node;
        }
        if(node.getLeft() == null && node.getRight() == null){
            return null;
        }
        if(node.getValue().compareTo(item) < 0){
            return findNodeFrom(node.getRight(), item);
        }
        return findNodeFrom(node.getLeft(), item);
    }

    //returns the BstNode that contains a given value, or unll if no such BstNode exists
    public Treeable<E> findNode(E item)
    {
        if(rootNode == null){
            throw new IllegalArgumentException("No tree");
        }
        return findNodeFrom(rootNode, item);
    }

    public ArrayList<E> range(E lowBound, E highBound)
    {
        ArrayList<E> resultList = new ArrayList<E>();
        Treeable<E> start = rootNode;
        range(start, lowBound, highBound, resultList);
        return resultList;
    }        

    private void range(Treeable<E> start, E lowBound, E highBound, ArrayList<E> listOfNodes)
    {
        if(start == null){
            return;
        }
        range(start.getLeft(), lowBound, highBound, listOfNodes);
        if(start.getValue().compareTo(highBound)>0){
            return;
        }
        if(start.getValue().compareTo(lowBound)>=0){
            listOfNodes.add(start.getValue());
        }
        range(start.getRight(), lowBound, highBound, listOfNodes);

    }
    private String pathToNode(E i, String ans, Treeable<E> node){
        if (node == null){
            return ans;
        }

        ans += node.getValue();

        if(node.getValue().equals(i)){
            return ans;
        }
        if(node.getValue().compareTo(i)<0){
            return pathToNode(i,ans,node.getRight());
        }
        return pathToNode(i,ans,node.getLeft());
    }

    public String pathToNode(E i)
    {
        return pathToNode(i, "", rootNode);
    }

    //return the number of nodes in the BST
    private int sizeFrom(Treeable<E> node){
        if(node == null){
            return 0;
        }
        return sizeFrom(node.getRight()) + sizeFrom(node.getLeft()) + 1;
    }
    public int size()
    {
        return sizeFrom(rootNode);
    }

    public void rebalance()
    {
        ArrayList<E> inOrderList = inOrderList();
        int start = 0;
        int end = inOrderList.size() - 1;
        BST newBST = new BST();
        newBST.bstFromList(inOrderList, start, end);
        rootNode = newBST.rootNode;
    } 

    
    //adds the values from ArrayList<E> values starting at position start and going to position end, to the BST
    private void bstFromList(ArrayList<E> values, int start, int end)
    {
        int mid =(start+end)/2;
        if(start > end){
            return;
        }
        this.addNode(values.get(mid));
        bstFromList(values, start, mid-1);
        bstFromList(values, mid+1, end);
    }  

    private Treeable<E> minValueFrom(Treeable<E> node){
        if(node.getLeft() == null){
            return node;
        }
        return minValueFrom(node.getLeft());
    }
    public E minValue()
    {
        if(rootNode == null){
            throw new UnsupportedOperationException("No tree");
        }
        return minValueFrom(rootNode).getValue();
    }

    private Treeable<E> maxValueFrom(Treeable<E> node){
        if(node.getRight() == null){
            return node;
        }
        return maxValueFrom(node.getRight());
    }

    public E maxValue()
    {
        if(rootNode == null){
            throw new UnsupportedOperationException("No tree");
        }
        return maxValueFrom(rootNode).getValue();
    }
}