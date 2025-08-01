package hackthoncatalog;

import java.io.*;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import org.json.JSONObject;


public class PolynomialSecretFinder {

    static class Point {
        int x;
        BigInteger y;

        Point(int x, BigInteger y) {
            this.x = x;
            this.y = y;
        }
    }

    public static void main(String[] args) throws Exception {
        String jsonContent = new String(Files.readAllBytes(new File("input.json").toPath()));
        JSONObject obj = new JSONObject(jsonContent);
        JSONObject keys = obj.getJSONObject("keys");
        int n = keys.getInt("n");
        int k = keys.getInt("k");

        List<Point> points = new ArrayList<>();

        for (String key : obj.keySet()) {
            if (key.equals("keys")) continue;
            int x = Integer.parseInt(key);
            JSONObject pair = obj.getJSONObject(key);
            int base = Integer.parseInt(pair.getString("base"));
            String value = pair.getString("value");
            BigInteger y = new BigInteger(value, base);
            points.add(new Point(x, y));
        }

        // Sort by x for consistency and pick first k points
        points.sort(Comparator.comparingInt(p -> p.x));
        List<Point> selected = points.subList(0, k);

        // Lagrange interpolation at x = 0 to find constant term
        BigInteger secret = lagrangeInterpolationAtZero(selected);
        System.out.println("Secret (c) = " + secret);
    }

    static BigInteger lagrangeInterpolationAtZero(List<Point> points) {
        BigInteger result = BigInteger.ZERO;
        int size = points.size();

        for (int i = 0; i < size; i++) {
            BigInteger xi = BigInteger.valueOf(points.get(i).x);
            BigInteger yi = points.get(i).y;
            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;

            for (int j = 0; j < size; j++) {
                if (i == j) continue;
                BigInteger xj = BigInteger.valueOf(points.get(j).x);
                numerator = numerator.multiply(xj.negate());
                denominator = denominator.multiply(xi.subtract(xj));
            }

            BigInteger term = yi.multiply(numerator).divide(denominator);
            result = result.add(term);
        }

        return result;
    }
}
