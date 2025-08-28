import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import org.json.JSONObject;

public class SecretRecover {

    // Fraction class to handle exact rational arithmetic
    static final class Fraction {
        final BigInteger num;
        final BigInteger den;

        Fraction(BigInteger n, BigInteger d) {
            if (d.signum() == 0) throw new ArithmeticException("denominator 0");
            if (d.signum() < 0) { n = n.negate(); d = d.negate(); }
            BigInteger g = n.gcd(d);
            if (!g.equals(BigInteger.ONE)) {
                n = n.divide(g);
                d = d.divide(g);
            }
            this.num = n; this.den = d;
        }

        static Fraction of(BigInteger n) { return new Fraction(n, BigInteger.ONE); }

        Fraction add(Fraction o) {
            return new Fraction(this.num.multiply(o.den).add(o.num.multiply(this.den)),
                                this.den.multiply(o.den));
        }
        Fraction mul(Fraction o) {
            return new Fraction(this.num.multiply(o.num), this.den.multiply(o.den));
        }
    }

    public static void main(String[] args) throws IOException {
        String path = "input.json"; // default file
        String json = Files.readString(Paths.get(path));
        JSONObject obj = new JSONObject(json);

        int k = obj.getJSONObject("keys").getInt("k");

        List<BigInteger> xs = new ArrayList<>();
        List<BigInteger> ys = new ArrayList<>();

        for (String key : obj.keySet()) {
            if ("keys".equals(key)) continue;
            int x = Integer.parseInt(key);
            JSONObject p = obj.getJSONObject(key);
            int base = Integer.parseInt(p.getString("base"));
            String val = p.getString("value");
            BigInteger y = new BigInteger(val, base);
            xs.add(BigInteger.valueOf(x));
            ys.add(y);
        }

        // sort by x
        List<int[]> order = new ArrayList<>();
        for (int i = 0; i < xs.size(); i++) order.add(new int[]{xs.get(i).intValue(), i});
        order.sort(Comparator.comparingInt(a -> a[0]));

        List<BigInteger> useX = new ArrayList<>();
        List<BigInteger> useY = new ArrayList<>();
        for (int i = 0; i < k; i++) {
            int idx = order.get(i)[1];
            useX.add(xs.get(idx));
            useY.add(ys.get(idx));
        }

        Fraction secret = lagrangeAtZero(useX, useY);

        System.out.println("Secret (c = f(0)) = " + secret.num);
    }

    private static Fraction lagrangeAtZero(List<BigInteger> X, List<BigInteger> Y) {
        int k = X.size();
        Fraction sum = new Fraction(BigInteger.ZERO, BigInteger.ONE);
        for (int i = 0; i < k; i++) {
            Fraction term = Fraction.of(Y.get(i));
            for (int j = 0; j < k; j++) {
                if (i == j) continue;
                BigInteger num = X.get(j).negate();                 
                BigInteger den = X.get(i).subtract(X.get(j));       
                term = term.mul(new Fraction(num, den));
            }
            sum = sum.add(term);
        }
        return sum;
    }
}
