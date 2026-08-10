import com.amigoscode.framework.MiniSpring;

// A compact source file (Java 25): no class declaration, no static, no String[] args.
// The class is implicitly declared, which means two things here:
//   1. it has no name we can reference — there is no `Main.class` to pass
//   2. it lives in the unnamed package, which MiniSpring cannot scan
// So we name the package to scan ourselves.
void main() {
    MiniSpring.run("com.amigoscode", 8080);
}
