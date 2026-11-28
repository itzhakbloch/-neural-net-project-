public class NeuralNetwork {
    private int inputNodes;
    private int hiddenNodes;
    private int outputNodes;

    private Matrix weights_hi;
    private Matrix weights_oh;
    private Matrix bias_h;
    private Matrix bias_o;

    private double learningRate;

    public NeuralNetwork(int inputNodes, int hiddenNodes, int outputNodes) {
        if (inputNodes <= 0 || hiddenNodes <= 0 || outputNodes <= 0) {
            throw new IllegalArgumentException("Error: one argument is missing.");
        }
        this.inputNodes = inputNodes;
        this.hiddenNodes = hiddenNodes;
        this.outputNodes = outputNodes;

        this.weights_hi = new Matrix(hiddenNodes, inputNodes);
        this.weights_oh = new Matrix(outputNodes, hiddenNodes);
        this.bias_h = new Matrix(hiddenNodes, 1);
        this.bias_o = new Matrix(outputNodes, 1);

        weights_hi.randomize();
        weights_oh.randomize();
        bias_h.randomize();
        bias_o.randomize();

        learningRate = 0.1;
    }

    private static double sigmoid(double x) {
        return 1 / (1 + Math.exp(-x));
    }

    private static double dsigmoid(double y) {
        return y * (1 - y);
    }

    private Matrix forwardLayer(Matrix weights, Matrix bias, Matrix input) {
        Matrix result = Matrix.dotProduct(weights, input);
        result.add(bias);
        result.applyFunction(x -> sigmoid(x));
        return result;
    }

    public double[] predict(double[] inputArray) {
        if (inputArray == null || inputArray.length != this.inputNodes) {
            throw new IllegalArgumentException("Error: the array isn't match.");
        }
        Matrix input = Matrix.fromArray(inputArray);

        Matrix hidden = forwardLayer(this.weights_hi, this.bias_h, input);
        Matrix output = forwardLayer(this.weights_oh, this.bias_o, hidden);

        return output.toArray();
    }

    private void updateLayer(Matrix layerOutput, Matrix layerError, Matrix prevInput, Matrix weight, Matrix bias) {
        Matrix gradients = Matrix.mapToNew(layerOutput, y -> dsigmoid(y));
        gradients.multiplyElementWise(layerError);
        gradients.scale(this.learningRate);
        bias.add(gradients);
        Matrix prevInputT = Matrix.transpose(prevInput);
        Matrix deltas = Matrix.dotProduct(gradients, prevInputT);
        weight.add(deltas);

    }

    public void train(double[] inputArray, double[] targetArray) {
        if (inputArray == null || targetArray == null) {
            throw new IllegalArgumentException("Error: null.");
        }
        if (inputArray.length != this.inputNodes || targetArray.length != this.outputNodes) {
            throw new IllegalArgumentException("Error: not match.");
        }

        Matrix input = Matrix.fromArray(inputArray);
        Matrix hidden = forwardLayer(this.weights_hi, this.bias_h, input);
        Matrix target = Matrix.fromArray(targetArray);
        Matrix output = forwardLayer(this.weights_oh, this.bias_o, hidden);
        Matrix outputErrors = Matrix.subtract(target, output);

        updateLayer(output, outputErrors, hidden, this.weights_oh, this.bias_o);

        Matrix weights_ohT = Matrix.transpose(this.weights_oh);
        Matrix hiddenErrors = Matrix.dotProduct(weights_ohT, outputErrors);

        updateLayer(hidden, hiddenErrors, input, this.weights_hi, this.bias_h);
    }

}