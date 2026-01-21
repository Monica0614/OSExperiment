package System;

// 进程的数据结构 PCB（Process Control Block）
public class Process {
    // 进程 ID
    private int id;
    // 运行时间（或预计运行时间）
    private int RunTime;
    // 优先级
    private int Priority;
    // 当前状态（如 就绪、运行、阻塞 等）
    private String State;
    // 进程属性（如 独立进程、同步进程）
    private String Properties;
    // 占用的内存大小
    private int Size;
    // 前驱进程的 ID（用于同步或依赖关系）
    private int former;
    // 后继进程的 ID
    private int latter;

    // 无参构造函数：用于初始化默认进程
    public Process() {
        RunTime = 0;
        Priority = 100;
        State = "未添加";
        Properties = "未添加";
        Size = 0;
    }

    // 带参构造函数：用于创建一个完整的进程对象
    public Process(int n, int a, int b, String c, String d, int f) {
        id = n;           // 进程 ID
        RunTime = a;      // 运行时间
        Priority = b;     // 优先级
        State = c;        // 状态
        Properties = d;   // 属性
        Size = f;         // 内存大小
        former = -1;      // 默认无前驱

        // 如果属性中包含前驱信息，提取其 ID
        if (d.substring(0, 4).equals("进程前趋")) {
            former = Integer.parseInt(d.substring(5));
        }
        // 如果属性中包含后继信息，提取其 ID
        else if (d.substring(0, 4).equals("进程后继")) {
            latter = Integer.parseInt(d.substring(5));
            former = -1;
        }
    }

    // 获取进程 ID
    public int get_id() { return id; }

    // 获取前驱进程 ID
    public int get_former() { return former; }

    // 获取进程内存大小
    public int get_size() { return Size; }

    // 获取进程优先级
    public int get_priority() { return Priority; }

    // 获取进程运行时间
    public int get_time() { return RunTime; }

    // 获取进程状态
    public String get_state() { return State; }

    // 获取进程属性
    public String get_properties() { return Properties; }

    // 设置进程状态
    public void set_state(String a) { State = a; }

    // 设置运行时间
    public void set_time(int a) { RunTime = a; }

    // 设置优先级
    public void set_priority(int a) { Priority = a; }

    // 将进程的关键信息拼接为字符串，方便展示
    public String display() {
        String run = Integer.toString(RunTime);
        String youxian = Integer.toString(Priority);
        String big = Integer.toString(Size);
        return run + "-" + youxian + "-" + State + "-" + Properties + "-" + big;
    }
}
