import java.io.*;
import java.util.*;
import org.json.JSONObject;

public class PolynomialSolver {
    public static void main(String[] args) throws Exception {
        String jsonText = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("input.json")));
        JSONObject json = new JSONObject(jsonText);

        JSONObject keys = json.getJSONObject("keys");
        int n = keys.getInt("n");
        int k = keys.getInt("k");

        List<Integer> xList = new ArrayList<>();
        List<Long> yList = new ArrayList<>();

        for (String key : json.keySet()) {
            if (key.equals("keys")) continue;
            int x = Integer.parseInt(key);
            JSONObject root = json.getJSONObject(key);
            int base = Integer.parseInt(root.getString("base"));
            String val = root.getString("value");
            long y = Long.parseLong(val, base);

            xList.add(x);
            yList.add(y);
        }

        // Use first k points for interpolation
        double[] coeffs = lagrangeInterpolation(xList, yList, k);
        System.out.println("Polynomial Coefficients:");
        for (int i = 0; i < coeffs.length; i++) {
            System.out.printf("a%d = %.0f\n", i, coeffs[i]);
        }
    }

    // Lagrange Interpolation
    static double[] lagrangeInterpolation(List<Integer> x, List<Long> y, int k) {
        double[] coeffs = new double[k];
        for (int i = 0; i < k; i++) {
            double[] basis = new double[k];
            basis[0] = 1.0;
            for (int j = 0; j < k; j++) {
                if (i == j) continue;
                double[] temp = new double[k];
                for (int l = k - 1; l > 0; l--) {
                    temp[l] += basis[l - 1];
                    temp[l - 1] -= basis[l - 1] * x.get(j);
                }
                for (int l = 0; l < k; l++) basis[l] = temp[l];
                double denom = x.get(i) - x.get(j);
                for (int l = 0; l < k; l++) basis[l] /= denom;
            }
            for (int l = 0; l < k; l++) coeffs[l] += y.get(i) * basis[l];
        }
        return coeffs;
    }
}
