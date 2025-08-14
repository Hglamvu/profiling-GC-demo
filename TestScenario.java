public class TestScenario {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Usage: java TestScenario <scenario_number>");
            return;
        }
        
        int scenario = Integer.parseInt(args[0]);
        switch (scenario) {
            case 1:
                JavaServiceDemo.scenario1_NormalOperation();
                break;
            case 2:
                JavaServiceDemo.scenario2_MemoryLeak();
                break;
            case 3:
                JavaServiceDemo.scenario3_LargeObjectAllocation();
                break;
            case 4:
                JavaServiceDemo.scenario4_FrequentGC();
                break;
            default:
                System.out.println("Scenario must be 1-4");
        }
    }
}
