package ie.atu.sw;

import module java.base;

/**
 * A collection of static methods for doing maths on word vectors.
 * All four operations work element by element and return a new array.
 *
 * To avoid repeating the same loop four times, there is a private helper
 * called applyOperation. It takes a DoubleBinaryOperator (an
 * interface that takes two doubles and returns a double) and applies it
 * at every position in the array. Each public method just passes in the
 * right lambda for its operation.
 */
public class VectorMaths {

    /**
     * Adds two vectors element by element.
     * Running time: O(d) where d = number of dimensions (50).
     * One loop walks both vectors once, doing one addition per position.
     *
     * @param a first vector
     * @param b second vector
     * @return new vector where each element is a[i] + b[i]
     */
    public static double[] add(double[] a, double[] b) {
        return applyOperation(a, b, (x, y) -> x + y);
    }

    /**
     * Subtracts vector b from vector a element by element.
     * Running time: O(d) where d = number of dimensions (50).
     * One loop walks both vectors once, doing one subtraction per position.
     *
     * @param a first vector
     * @param b second vector
     * @return new vector where each element is a[i] - b[i]
     */
    public static double[] subtract(double[] a, double[] b) {
        return applyOperation(a, b, (x, y) -> x - y);
    }

    /**
     * Multiplies two vectors element by element.
     * Running time: O(d) where d = number of dimensions (50).
     * One loop walks both vectors once, doing one multiplication per position.
     *
     * @param a first vector
     * @param b second vector
     * @return new vector where each element is a[i] * b[i]
     */
    public static double[] multiply(double[] a, double[] b) {
        return applyOperation(a, b, (x, y) -> x * y);
    }

    /**
     * Divides vector a by vector b element by element.
     * Running time: O(d) where d = number of dimensions (50).
     * One loop walks both vectors once, doing one division per position.
     *
     * @param a the numerator vector
     * @param b the denominator vector
     * @return new vector where each element is a[i] / b[i]
     * @throws ArithmeticException if any element of b is zero
     */
    public static double[] divide(double[] a, double[] b) {
        return applyOperation(a, b, (x, y) -> {
            if (y == 0.0)
                throw new ArithmeticException("Division by zero");
            return x / y;
        });
    }

    /**
     * A private helper that loops over two vectors and applies any operation
     * at each position. All four public methods above use this to avoid
     * repeating the same loop logic four times.
     *
     * DoubleBinaryOperator is a built-in Java interface that takes
     * two doubles and returns a double.
     *
     * Running time: O(d) where d = number of dimensions.
     * One loop runs d times, applying the lambda once at each index.
     *
     * @param a  first vector
     * @param b  second vector
     * @param op the operation to apply at each index
     * @return new array with the operation applied at every position
     */
    private static double[] applyOperation(double[] a, double[] b, DoubleBinaryOperator op) {
    	double[] result = new double[a.length];
        for (int i = 0; i < a.length; i++)
            result[i] = op.applyAsDouble(a[i], b[i]);
        return result;
    }
}
