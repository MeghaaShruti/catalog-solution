BigInteger c = BigInteger.ZERO;
int k = X.size(); // number of points used

for (int i = 0; i < k; i++) {
    BigInteger term = Y.get(i);
    for (int j = 0; j < k; j++) {
        if (i == j) continue;
        BigInteger numerator = X.get(j).negate();      // (0 - x_j)
        BigInteger denominator = X.get(i).subtract(X.get(j)); // (x_i - x_j)
        term = term.multiply(numerator).divide(denominator);
    }
    c = c.add(term);
}

System.out.println("Constant term c = " + c);
