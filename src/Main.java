public class Main {

    public static void printArray(double[] arr) {
        for (int i = 0; i < arr.length; i++) {
            System.out.print(arr[i] + " ");
        }
        System.out.println();
    }

    public static String saveArray(double[] arr) {
        String save = "[";
        for (int i = 0; i < arr.length; i++) {
            save += arr[i] + ", ";
        }
        if (save.length() > 2) {
            save = save.substring(0, save.length() - 2);
        }
        save += "]";
        return save;
    }

    public static void main(String[] args) {

        NeuralNetwork test = new NeuralNetwork(2, 4, 1);
        double[][] inputs = { { 0, 0 }, { 0, 1 }, { 1, 0 }, { 1, 1 } };
        double[][] targets = { { 0 }, { 1 }, { 1 }, { 0 } };

        System.out.println("Before training:");
        for (int i = 0; i < 4; i++) {

            double out[] = test.predict(inputs[i]);

            printArray(out);
        }

        for (int i = 0; i < 500000; i++) {
            int index = (int) (Math.random() * 4);
            test.train(inputs[index], targets[index]);
        }
        ;
        System.out.println("After training:");
        for (int i = 0; i < 4; i++) {
            double out[] = test.predict(inputs[i]);

            printArray(out);
        }
    }

}
