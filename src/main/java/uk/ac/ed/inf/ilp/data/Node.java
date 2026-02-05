package uk.ac.ed.inf.ilp.data;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class Node implements Comparable<Node> {

    private Position currentNode;
    private Node parentNode;
    private double gScore;
    private double fScore;

    @Override
    public int compareTo(Node other) {
        // Compare the nodes based on their fScore (or gScore if needed)
        if (this.fScore < other.fScore) {
            return -1; // this node has a lower fScore, so it's "smaller"
        } else if (this.fScore > other.fScore) {
            return 1; // this node has a higher fScore, so it's "larger"
        }
        return 0; // If both have the same fScore, they are considered equal
    }
    


}
