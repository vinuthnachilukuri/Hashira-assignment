import java.io.*;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class HashiraPolynomial {
    public static void main(String[] args) throws Exception {
        // Read the JSON file
        String fileName = "input.json";
        String content = new String(Files.readAllBytes(Paths.get(fileName)));
        ObjectMapper mapper = new ObjectMapper();
        JsonNode rootNode = mapper.readTree(content);

        // Ask user which test case to run (1 or 2)
        System.out.println("Enter test case number to run (1 or 2): ");
        Scanner scanner = new Scanner(System.in);
        String testcaseKey = "testcase" + scanner.nextLine().trim();

        JsonNode testCaseNode = rootNode.get(testcaseKey);
        if (testCaseNode == null) {
            System.out.println("Invalid test case key.");
            return;
        }

        int n = testCaseNode.get("keys").get("n").asInt();
        int k = testCaseNode.get("keys").get("k").asInt();

        ArrayList<BigInteger> xList = new ArrayList<>();
        ArrayList<BigInteger> yList = new ArrayList<>();

        // Extract all root keys that are numeric
        ArrayList<Integer> allKeys = new ArrayList<>();
        Iterator<String> fields = testCaseNode.fieldNames();
        while (fields.hasNext()) {
            String key = fields.next();
            if (key.matches("[0-9]+")) {
                allKeys.add(Integer.valueOf(key));
            }
        }
        Collections.sort(allKeys);

        // Assign x = 1, 2, 3, ... for the first k points, decode y-values
        for (int i = 0; i < k; ++i) {
            String key = allKeys.get(i).toString();
            JsonNode node = testCaseNode.get(key);
            int base = Integer.parseInt(node.get("base").asText());
            String value = node.get("value").asText();

            xList.add(BigInteger.valueOf(i + 1)); // x-values: 1, 2, ...
            yList.add(new BigInteger(value, base)); // decode y value with base
        }

        BigInteger constant = lagrangeInterpolation(xList, yList);
        System.out.println("Constant term of the polynomial (f(0)) for " + testcaseKey + ":");
        System.out.println(constant);
    }

    // Lagrange interpolation method to find f(0)
    static BigInteger lagrangeInterpolation(ArrayList<BigInteger> x, ArrayList<BigInteger> y) {
        int n = x.size();
        BigInteger result = BigInteger.ZERO;

        for (int i = 0; i < n; i++) {
            BigInteger term = y.get(i);
            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;

            for (int j = 0; j < n; j++) {
                if (i != j) {
                    numerator = numerator.multiply(x.get(j).negate());
                    denominator = denominator.multiply(x.get(i).subtract(x.get(j)));
                }
            }
            term = term.multiply(numerator).divide(denominator);
            result = result.add(term);
        }
        return result;
    }
