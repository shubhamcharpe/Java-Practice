public class WhileLoopReverse {
    public static void main(String[] args) {
        int i = 10;
        int sum =0;
        do {
            System.out.println(i);
            i--;
            sum =sum+i;
        } while (i >= 1);
        System.out.println("Sum : "+sum);
    }
}