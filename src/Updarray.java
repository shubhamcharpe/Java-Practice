public class Updarray {
    public static void update(int marks[],int nonchangable) {
        nonchangable = 29;
         for(int i=0;i<marks.length;i++){
             marks[i]=marks[i]+1;
         }

    }
    public static void main(String[] args) {
        int marks[]={66,95,85};
        int nonchangable=10;
        update(marks,nonchangable);
        System.out.println("nonchangable value: "+nonchangable);
        //print marks
        for(int i=0;i<marks.length;i++){
            System.out.println(marks[i]+" ");
        }
    }
}
