import pascal.taie.Main;
import pascal.taie.World;
import pascal.taie.analysis.dataflow.analysis.constprop.*;
import pascal.taie.analysis.dataflow.fact.NodeResult;
import pascal.taie.analysis.defuse.*;
import pascal.taie.ir.IR;
import pascal.taie.ir.exp.*;
import pascal.taie.ir.stmt.*;
import pascal.taie.language.type.*;
import java.util.*;

public class Check {
    DefUse du;
    NodeResult<Stmt, CPFact> constants;

    // 同一个变量在不同位置读到的值可能不同
    record Step(Stmt use, Var var, boolean indirect) {}
    Set<Step> visited = new HashSet<>();
    Map<Integer, String> warnings = new TreeMap<>();

    static boolean isInteger(Type t) {
        return t instanceof IntType || t instanceof LongType;
    }

    Long getNumber(Stmt stmt, Var v) {
        if (v.isConst() && v.getConstValue() instanceof IntegerLiteral n)
            return n.getNumber().longValue();
        if (v.getType() instanceof IntType) {
            var value = constants.getInFact(stmt).get(v);
            if (value.isConstant()) return (long) value.getConstant();
        }
        return null;
    }

    boolean needWarning(Stmt stmt, ArithmeticExp exp) {
        Long a = getNumber(stmt, exp.getOperand1());
        Long b = getNumber(stmt, exp.getOperand2());
        if (b != null && (b == 0 || b == 1 || b == -1)) return false;
        if (a != null && a == 0) return false;
        return a == null || b == null || a % b != 0;
    }

    // 从浮点转换往前找，path 记录经过的源码行号
    void find(Stmt use, Var v, boolean indirect, String path) {
        if (!visited.add(new Step(use, v, indirect))) return;

        for (Stmt def : du.getDefs(use, v)) {
            String lines = path;
            if (def.getLineNumber() != use.getLineNumber())
                lines = def.getLineNumber() + " -> " + path;

            if (def instanceof Copy copy) {
                find(def, copy.getRValue(), indirect, lines);
            } else if (def instanceof Cast cast) {
                Var from = cast.getRValue().getValue();
                if (from.getType() instanceof IntType && cast.getLValue().getType() instanceof LongType)
                    find(def, from, indirect, lines);
            } else if (def instanceof Binary binary && binary.getRValue() instanceof ArithmeticExp exp) {
                if (!isInteger(exp.getType()) || exp.getOperator() == ArithmeticExp.Op.REM) continue;
                if (exp.getOperator() == ArithmeticExp.Op.DIV && needWarning(def, exp)) {
                    // 同一个除法能走多条路径时，只报一次，优先显示直接的那条
                    int id = def.getIndex();
                    if (!indirect || !warnings.containsKey(id)) {
                        String kind = indirect ? "间接" : "直接";
                        warnings.put(id, kind + "  " + exp + "  行号 " + lines);
                    }
                }
                // 即使已经找到了除法，里面也可能还有除法，如 a / (b / c)
                find(def, exp.getOperand1(), true, lines);
                find(def, exp.getOperand2(), true, lines);
            }
        }
    }

    int checkMethod(IR ir) {
        du = ir.getResult(DefUseAnalysis.ID);
        constants = ir.getResult(ConstantPropagation.ID);
        int count = 0;
        for (Stmt stmt : ir) {
            if (!(stmt instanceof Cast cast)) continue;
            Var v = cast.getRValue().getValue();
            Type to = cast.getLValue().getType();
            if (!isInteger(v.getType()) || !(to instanceof FloatType || to instanceof DoubleType)) continue;

            visited.clear();
            warnings.clear();
            find(stmt, v, false, String.valueOf(stmt.getLineNumber()));
            for (String warning : warnings.values())
                System.out.println(ir.getMethod().getName() + "  " + warning);
            count += warnings.size();
        }
        return count;
    }

    public static void main(String[] args) {
        if (args.length != 2) {
            System.err.println("请输入类目录和类名，例如 classes Example");
            System.exit(1);
        }
        Main.main("-cp", args[0], "--input-classes", args[1],
                "-a", "def-use", "-a", "const-prop", "-kr", "def-use,const-prop");
        var cls = World.get().getClassHierarchy().getClass(args[1]);
        if (cls == null || cls.isPhantom()) {
            System.err.println("找不到类 " + args[1]);
            System.exit(1);
        }
        Check checker = new Check();
        int total = 0;
        System.out.println("检查 " + args[1] + " 中的整数除法");
        for (var method : cls.getDeclaredMethods()) {
            if (!method.isAbstract() && !method.isNative())
                total += checker.checkMethod(method.getIR());
        }
        System.out.println("共 " + total + " 处可能丢失小数");
        if (total > 0) System.out.println("如果要保留小数，可以写成 (double) a / b。");
    }
}
