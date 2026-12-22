public class Example {
    static double average(int a, int b) {
        return a / b;
    }

    static double castAfter(int a, int b) {
        return (double) (a / b);
    }

    static double castBefore(int a, int b) {
        return (double) a / b;
    }

    static double add(int a, int b, int c) {
        int x = a / b;
        int y = x;
        long z = y;
        double result = z + c;
        return result;
    }

    static double branch(int a, int b, boolean flag) {
        int x = 0;
        if (flag) x = a / b;
        return x;
    }

    static double overwrite(int a, int b) {
        int x = a / b;
        x = a;
        return x;
    }

    static double exact() {
        int a = 12, b = 3;
        return a / b;
    }

    static double loop(int a, int b, int n) {
        int sum = 0;
        for (int i = 0; i < n; i++)
            sum += a / b;
        return sum;
    }

    static double nested(int a, int b, int c) {
        return a / (b / c);
    }

    static double folded() {
        return 10 / 3;
    }

    public static void main(String[] args) {
        System.out.println(average(15, 2));
        System.out.println(castAfter(15, 2));
        System.out.println(castBefore(15, 2));
    }
}
