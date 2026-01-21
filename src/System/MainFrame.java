
package System;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.util.ArrayList;

public class MainFrame extends JFrame implements ActionListener {
    // 最大支持 10 个进程对象
    private Process[] process = new Process[10];
    private int num = 0; // 当前已添加进程数量

    // 各类队列：reserve-后备，ready-就绪，pending-挂起，block-阻塞
    // 队列的最后一个元素用于记录当前队列长度
    private int[] reserve = {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, 0};
    private int[] ready =   {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, 0};
    private int[] pending = {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, 0};
    private int[] block =   {-1, -1, -1, -1, -1, -1, -1, -1, -1, -1, 0};

    // CPU 数组：cpu[1], cpu[2] 表示两个CPU核的当前进程编号；cpu[0] 表示CPU使用情况状态码
    private int[] cpu = {3, -1, -1};
//3都空闲，0都在忙


    // 内存管理：memory_space 保存每块内存大小，memory_use 保存对应使用者（-1表示空闲）
    //  使用两个 ArrayList 模拟内存连续块分配：
    //  memory_space：每块内存的大小
    //  memory_use：该块是否被占用（-1 空闲，>=0 为进程ID）
    private ArrayList<Integer> memory_space = new ArrayList<>();
    private ArrayList<Integer> memory_use = new ArrayList<>();

    // Swing UI 组件定义区（标签、按钮、输入框等）
    private JPanel display_p = new JPanel();//内容
    private JLabel reserve_l1 = new JLabel("后备队列");//标题
    private JLabel reserve_l2 = new JLabel();
    private JLabel ready_l1 = new JLabel("就绪队列");
    private JLabel ready_l2 = new JLabel();
    private JLabel block_l1 = new JLabel("阻塞队列");
    private JLabel block_l2 = new JLabel();
    private JLabel pending_l1 = new JLabel("挂起队列");
    private JLabel pending_l2 = new JLabel();
    private JLabel cpu_l1 = new JLabel("CPU1");
    private JLabel cpu_l2 = new JLabel("CPU2");
    private JLabel running_l1 = new JLabel();
    private JLabel running_l2 = new JLabel();
    private JLabel cpu_i1 = new JLabel();
    private JLabel cpu_i2 = new JLabel();
    private JLabel runtime_l = new JLabel("运行时间");
    private JLabel priority_l = new JLabel("优先级");
    private JLabel state_l = new JLabel("进程状态");
    private JLabel size_l = new JLabel("空间大小");
    private JLabel pendId_l = new JLabel("进程ID");
    private JLabel process_l = new JLabel("进程信息");
    private JLabel memory_l = new JLabel("内存分配");
    private JLabel back_l = new JLabel();

    private JTextField runtime_t = new JTextField();
    private JTextField priority_t = new JTextField();
    private JTextField former_t = new JTextField();
    private JTextField latter_t = new JTextField();
    private JTextField size_t = new JTextField();
    private JTextField ID_t = new JTextField();

    private JButton independent_b = new JButton("独立进程");
    private JButton synchronization_b = new JButton("同步进程");
    private JButton add_b = new JButton("添加进程");
    private JButton finish_b = new JButton("结束添加");
    private JButton start_b = new JButton("开始运行");
    private JButton next_b = new JButton("下一步");
    private JButton pending_b = new JButton("挂起进程");
    private JButton unhook_b = new JButton("解除挂起");

    private ButtonGroup group = new ButtonGroup();
    private JTable process_t;
    private JTable memory_t;
    private DefaultTableModel firstTableModel = new DefaultTableModel();

    /**
     * 构造函数，初始化 GUI 界面
     */
    public MainFrame() {
        // 基本窗口设置
        //主界面
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // 设置关闭窗口时退出程序
        this.setTitle("主界面"); // 设置窗口标题
        this.setSize(1000, 666); // 设置窗口大小
        this.setVisible(true); // 设置窗口可见

        this.add(display_p); // 将主面板添加到 JFrame 中
        display_p.setLayout(null); // 设置布局为 null，自定义组件位置
        display_p.setSize(1000, 666); // 设置面板大小

        //中间队列界面设计：后备队列标签
        display_p.add(reserve_l1);
        reserve_l1.setLocation(440, 5);
        reserve_l1.setSize(140, 40);
        reserve_l1.setFont(new Font("楷体", Font.PLAIN,20));
        reserve_l1.setHorizontalAlignment(JLabel.CENTER);

        // 后备队列显示标签
        display_p.add(reserve_l2);
        reserve_l2.setLocation(360, 60);
        reserve_l2.setSize(300, 50);
        reserve_l2.setFont(new Font("楷体", Font.PLAIN,20));
        reserve_l2.setHorizontalAlignment(JLabel.CENTER);
        reserve_l2.setOpaque(true);
        reserve_l2.setBackground(Color.PINK);
        reserve_l2.setText("队列为空");

        // 就绪队列标签
        display_p.add(ready_l1);
        ready_l1.setBounds(360, 127, 150, 40);
        ready_l1.setFont(new Font("楷体", Font.PLAIN,20));
        ready_l1.setHorizontalAlignment(JLabel.CENTER);
        ready_l1.setVisible(true);

        // 就绪队列显示标签
        display_p.add(ready_l2);
        ready_l2.setLocation(360, 184);
        ready_l2.setSize(150, 50);
        ready_l2.setFont(new Font("楷体", Font.PLAIN,20));
        ready_l2.setHorizontalAlignment(JLabel.CENTER);
        ready_l2.setOpaque(true);
        ready_l2.setBackground(Color.PINK);
        ready_l2.setText("队列为空");

        // 阻塞队列标签
        display_p.add(block_l1);
        block_l1.setBounds(515, 127, 150, 40);
        block_l1.setFont(new Font("楷体", Font.PLAIN,20));
        block_l1.setHorizontalAlignment(JLabel.CENTER);
        block_l1.setVisible(true);

        // 阻塞队列显示标签
        display_p.add(block_l2);
        block_l2.setLocation(515, 184);
        block_l2.setSize(150, 50);
        block_l2.setFont(new Font("楷体", Font.PLAIN,20));
        block_l2.setHorizontalAlignment(JLabel.CENTER);
        block_l2.setOpaque(true);
        block_l2.setBackground(Color.PINK);
        block_l2.setText("队列为空");

        // 挂起队列标签
        display_p.add(pending_l1);
        pending_l1.setBounds(440, 251, 140, 40);
        pending_l1.setFont(new Font("楷体", Font.PLAIN,20));
        pending_l1.setHorizontalAlignment(JLabel.CENTER);
        pending_l1.setVisible(true);

        // 挂起队列显示标签
        display_p.add(pending_l2);
        pending_l2.setLocation(360, 308);
        pending_l2.setSize(300, 50);
        pending_l2.setFont(new Font("楷体", Font.PLAIN,20));
        pending_l2.setHorizontalAlignment(JLabel.CENTER);
        pending_l2.setOpaque(true);
        pending_l2.setBackground(Color.PINK);
        pending_l2.setText("队列为空");

        // CPU1、CPU2 标签
        display_p.add(cpu_l1);
        cpu_l1.setBounds(365, 370, 140, 40);
        cpu_l1.setFont(new Font("楷体", Font.PLAIN,20));
        cpu_l1.setHorizontalAlignment(JLabel.CENTER);
        cpu_l1.setVisible(true);

        display_p.add(cpu_l2);
        cpu_l2.setBounds(525, 370, 140, 40);
        cpu_l2.setFont(new Font("楷体", Font.PLAIN,20));
        cpu_l2.setHorizontalAlignment(JLabel.CENTER);
        cpu_l2.setVisible(true);

        // CPU运行进程显示区域
        display_p.add(running_l1);
        running_l1.setBounds(355, 440, 140, 40);
        running_l1.setFont(new Font("楷体", Font.PLAIN,20));
        running_l1.setHorizontalAlignment(JLabel.CENTER);
        running_l1.setVisible(true);
        running_l1.setText("无运行进程");

        display_p.add(running_l2);
        running_l2.setBounds(525, 440, 140, 40);
        running_l2.setFont(new Font("楷体", Font.PLAIN,20));
        running_l2.setHorizontalAlignment(JLabel.CENTER);
        running_l2.setVisible(true);
        running_l2.setText("无运行进程");

        // CPU图标标签（可视化占位）
        display_p.add(cpu_i1);
        cpu_i1.setBounds(350, 420, 150, 150);
        cpu_i1.setVisible(true);

        display_p.add(cpu_i2);
        cpu_i2.setBounds(520, 420, 150, 150);
        cpu_i2.setVisible(true);

        // 右侧操作区：运行时间输入框
        display_p.add(runtime_l);
        runtime_l.setBounds(700, 10, 140, 50);
        runtime_l.setFont(new Font("楷体", Font.PLAIN,20));
        runtime_l.setHorizontalAlignment(JLabel.CENTER);
        runtime_l.setVisible(true);

        display_p.add(runtime_t);
        runtime_t.setFont(new Font("楷体", Font.PLAIN,20));
        runtime_t.setBackground(Color.white);
        runtime_t.setForeground(Color.black);
        runtime_t.setBounds(840, 10, 140, 50);

        // 优先级输入框
        display_p.add(priority_l);
        priority_l.setBounds(700, 70, 140, 50);
        priority_l.setFont(new Font("楷体", Font.PLAIN,20));
        priority_l.setHorizontalAlignment(JLabel.CENTER);

        display_p.add(priority_t);
        priority_t.setFont(new Font("楷体", Font.PLAIN,20));
        priority_t.setBackground(Color.white);
        priority_t.setForeground(Color.black);
        priority_t.setBounds(840, 70, 140, 50);
// 添加进程属性选择标签
        display_p.add(state_l);
        state_l.setFont(new Font("楷体", Font.PLAIN, 20));
        state_l.setBounds(700, 130, 300, 50);
        state_l.setHorizontalAlignment(JLabel.CENTER); // 居中显示标签文字

// 添加“独立”按钮（表示进程为独立进程）
        display_p.add(independent_b);
        independent_b.setBounds(730, 185, 100, 30);

// 添加“同步”按钮（表示进程需同步执行）
        display_p.add(synchronization_b);
        synchronization_b.setBounds(870, 185, 100, 30);

// 将两个按钮加入按钮组，保证只能二选一
        group.add(independent_b);
        group.add(synchronization_b);

// 为两个按钮添加事件监听器
        independent_b.addActionListener(this);
        synchronization_b.addActionListener(this);

// 添加同步前驱文本框（用于输入同步关系中的前一个进程）
        display_p.add(former_t);
        former_t.setFont(new Font("楷体", Font.PLAIN, 20));
        former_t.setBackground(Color.white);
        former_t.setForeground(Color.black);
        former_t.setBounds(705, 220, 135, 50);

// 添加同步后继文本框（用于输入同步关系中的后一个进程）
        display_p.add(latter_t);
        latter_t.setFont(new Font("楷体", Font.PLAIN, 20));
        latter_t.setBackground(Color.white);
        latter_t.setForeground(Color.black);
        latter_t.setBounds(845, 220, 140, 50);

// 添加空间大小输入提示标签
        display_p.add(size_l);
        size_l.setBounds(700, 280, 140, 50);
        size_l.setFont(new Font("楷体", Font.PLAIN, 20));
        size_l.setHorizontalAlignment(JLabel.CENTER);

// 添加空间大小输入框
        display_p.add(size_t);
        size_t.setFont(new Font("楷体", Font.PLAIN, 20));
        size_t.setBackground(Color.white);
        size_t.setForeground(Color.black);
        size_t.setBounds(840, 280, 140, 50);

// 添加“添加进程”按钮
        display_p.add(add_b);
        add_b.setFont(new Font("楷体", Font.PLAIN, 20));
        add_b.setBounds(700, 340, 140, 50);
        add_b.addActionListener(this);

// 添加“结束进程”按钮
        display_p.add(finish_b);
        finish_b.setFont(new Font("楷体", Font.PLAIN, 20));
        finish_b.setBounds(845, 340, 140, 50);
        finish_b.addActionListener(this);

// 添加“启动进程”按钮
        display_p.add(start_b);
        start_b.setFont(new Font("楷体", Font.PLAIN, 20));
        start_b.setBounds(700, 400, 140, 50);
        start_b.addActionListener(this);

// 添加“下一步执行”按钮（模拟调度执行）
        display_p.add(next_b);
        next_b.setFont(new Font("楷体", Font.PLAIN, 20));
        next_b.setBounds(845, 400, 140, 50);
        next_b.addActionListener(this);

// 添加挂起进程 ID 标签
        display_p.add(pendId_l);
        pendId_l.setFont(new Font("楷体", Font.PLAIN, 20));
        pendId_l.setBounds(700, 460, 140, 50);
        pendId_l.setHorizontalAlignment(JLabel.CENTER);

// 输入待挂起的进程 ID
        display_p.add(ID_t);
        ID_t.setFont(new Font("楷体", Font.PLAIN, 20));
        ID_t.setBounds(845, 460, 140, 50);

// 添加“挂起进程”按钮
        display_p.add(pending_b);
        pending_b.setFont(new Font("楷体", Font.PLAIN, 20));
        pending_b.setBounds(700, 520, 140, 50);
        pending_b.addActionListener(this);

// 添加“恢复挂起”按钮
        display_p.add(unhook_b);
        unhook_b.setFont(new Font("楷体", Font.PLAIN, 20));
        unhook_b.setBounds(845, 520, 140, 50);
        unhook_b.addActionListener(this);
/////
// 重新创建滚动面板用于展示进程信息表（初始为空）
        Object[][] tableDate = {};
        JScrollPane proces_s = new JScrollPane(process_t);
        display_p.add(proces_s);
        proces_s.setBounds(10, 60, 330, 275);

// 添加进程信息表标题标签
        display_p.add(process_l);
        process_l.setLocation(0, 0);
        process_l.setSize(350, 40);
        process_l.setFont(new Font("楷体", Font.PLAIN, 20));
        process_l.setVisible(true);
        process_l.setHorizontalAlignment(JLabel.CENTER);
////
// 左侧内存使用表格（初始化示例数据）
        Object[][] memoryData = {
                {0, 30, "系统占用"},    // 系统已用内存
                {30, 150, "未分配"}     // 空闲内存区域
        };
        String[] memoryName = {"基址", "空间", "分配情况"};
        memory_t = new JTable(memoryData, memoryName) {
            public boolean isCellEditable(int row, int column) {
                return false; // 禁止用户修改表格内容
            }
        };

// 将内存表格添加至滚动面板中，并添加到界面
        JScrollPane memory_s = new JScrollPane(memory_t);
        display_p.add(memory_s);
        memory_s.setBounds(10, 365, 330, 205);

// 设置内存表格每行的高度
        memory_t.setRowHeight(0, 30);
        memory_t.setRowHeight(1, 150);

// 初始化内存分区空间及使用状态
        memory_space.add(30);     // 系统区大小
        memory_space.add(150);    // 可用区大小
        memory_use.add(-2);       // 系统区（不可用）
        memory_use.add(-1);       // 可用区（-1 表示可分配）

// 添加内存信息标签标题
        display_p.add(memory_l);
        memory_l.setLocation(0, 330);
        memory_l.setSize(350, 40);
        memory_l.setFont(new Font("楷体", Font.PLAIN, 20));
        memory_l.setVisible(true);
        memory_l.setHorizontalAlignment(JLabel.CENTER);

        //底图背景

        // 添加背景图片标签 back_l 到主面板 display_p 中
        display_p.add(back_l);
// 设置背景图片的位置为左上角 (0, 0)
        back_l.setLocation(0, 0);
// 设置背景图片的尺寸，覆盖主界面区域
        back_l.setSize(700, 618);
// 设置背景图片可见
        back_l.setVisible(true);


        //////


// 初始化进程信息表的表头字段
        String[] columnNames = {"进程ID", "运行时间", "优先级", "状态", "进程属性", "空间大小"};
// 创建一个空的表格模型 firstTableModel，用于存放进程数据
        firstTableModel = new DefaultTableModel(columnNames, 0);
// 使用该模型创建 JTable 实例，用于显示进程信息
        process_t = new JTable(firstTableModel);

// 创建一个滚动面板，包装表格，使表格内容可滚动
        JScrollPane scrollPane = new JScrollPane(process_t);
// 设置滚动面板的位置和大小
        scrollPane.setBounds(10, 40, 340, 300);
// 将滚动面板添加到主面板 display_p 中
        display_p.add(scrollPane);

    }
    // 队列排序函数：冒泡排序
    // 对指定队列按优先级进行降序排序（冒泡排序）
    public void sortQueue(int[] queue){
        for(int i=0;i<queue[10]-1;i++){
            for(int j=0;j<queue[10]-1-i;j++){
                if(process[queue[j]].get_priority()<process[queue[j+1]].get_priority()){
                    int a=queue[j];
                    queue[j]=queue[j+1];
                    queue[j+1]=a;
                }
            }
        }
    }

    // 将所有未开始的进程加入后备队列，并更新其状态，然后排序
    public void toReserve(){
        for(int i=0;i<num;i++){
            if(process[i].get_state().equals("未开始")){
                reserve[reserve[10]]=i; // 将进程编号放入后备队列
                reserve[10]++; // 更新后备队列长度
                process[i].set_state("后备队列");
            }
        }
        sortQueue(reserve); // 按优先级排序后备队列，实现实时更新
    }

    // 将后备队列第一个进程移入就绪队列并尝试分配内存
    //space大小，use是否空闲，-1则空闲否则显示对应的序号
    public void reserveToReady() {
        for (int j = 1; ; j++) {
            if (j >= memory_space.size()) break;

            // 如果内存块是空闲的，且大小足够
            if ((memory_use.get(j) == -1) && (memory_space.get(j) >= process[reserve[0]].get_size())) {
                // 划分一块内存给该进程
                memory_use.add(j, reserve[0]); // 标记：这个内存块由该进程使用
                memory_space.add(j, process[reserve[0]].get_size()); // 分割出新块

                // 剩下的空间更新为减去刚分出去的大小
                memory_space.set(j + 1, memory_space.get(j + 1) - process[reserve[0]].get_size());

                // 修改状态并加入就绪队列
                ready[ready[10]] = reserve[0];
                process[reserve[0]].set_state("就绪队列");
                break;
            }
        }

        // 更新队列指针，移除 reserve[0]
        reserve[10]--;
        ready[10]++;
        for (int i = 0; i < reserve[10]; i++) {
            reserve[i] = reserve[i + 1];
        }
    }

    // 将阻塞队列中指定编号的进程移入就绪队列
    public void blockToReady(int n){
        ready[ready[10]]=block[n];
        ready[10]++;
        sortQueue(ready); // 重新排序就绪队列
        block[10]--; // 阻塞队列长度减少
        // 修正阻塞队列
        for(;n<block[10];n++){
            block[n]=block[n+1];
        }
    }

    // 将就绪队列第一个进程转移至阻塞队列
    public void readyToBlock(){
        block[block[10]]=ready[0];
        block[10]++;
        ready[10]--;
        // 修正就绪队列
        for(int i=0;i<ready[10];i++){
            ready[i]=ready[i+1];
        }
    }

    // 将就绪队列第一个进程分配给指定 CPU（cpu_n），若当前 CPU 被占用，则进行抢占
    public void readyToCPU(int cpu_n){
        if(cpu[cpu_n]==-1){ // 如果目标 CPU 空闲
            cpu[cpu_n]=ready[0];
            System.out.println(ready[0]+"进入"+"cpu"+cpu_n+"!");
            process[ready[0]].set_state("运行中");
            ready[10]--;
            // 移除就绪队列首进程
            for(int i=0;i<ready[10];i++){
                ready[i]=ready[i+1];
            }
        }
        else{ // 否则进行抢占
            int temp=cpu[cpu_n]; // 当前运行进程编号
            cpu[cpu_n]=ready[0];
            process[ready[0]].set_state("运行中");
            System.out.println(ready[0]+"进入"+"cpu"+cpu_n+"?");
            ready[0]=temp; // 被抢占的进程回到就绪队列
            process[temp].set_state("就绪队列");
            sortQueue(ready);//重新给就绪队列排序
        }
        // 更新 CPU 状态标识 cpu[0]
        if(cpu[1]==-1&&cpu[2]==-1){
            cpu[0]=3;
        }//都空闲
        else if(cpu[1]!=-1&&cpu[2]==-1){
            cpu[0]=2;
        }
        else if(cpu[1]==-1&&cpu[2]!=-1){
            cpu[0]=1;
        }
        else{
            cpu[0]=0;
        }
    }

    // 执行一个时间片，每个 CPU 执行其对应进程
    public void CPURun(){
        for(int i=1;i<3;i++){ // 遍历两个 CPU
            if(cpu[i]==-1){
                continue;// 当前 CPU 是空闲的，跳过
            }
            else{
                // 减少运行时间与优先级
                process[cpu[i]].set_time(process[cpu[i]].get_time() - 1); // 执行一个时间片
                process[cpu[i]].set_priority(process[cpu[i]].get_priority() - 1); // 降低优先级

                // 若进程完成
                if(process[cpu[i]].get_time()==0){
                    processOver(cpu[i]); // 释放资源并更新状态
                    cpu[i]=-1;
                    cpu[0]=i; // 记录最近空闲的是哪个 CPU
                }
            }
        }
    }

    //进程运行完毕后，在进程执行完毕后，释放它占用的内存，
    // 并尝试合并空闲内存块。这是典型的“动态分区内存回收”逻辑。。
        public void processOver(int p){
            process[p].set_state("已结束");
            for(int j=0;j<memory_space.size();j++){
                if(memory_use.get(j)==p){
                    //遍历所有内存块，找出当前进程 p 所占用的内存块。
                    memory_use.set(j,-1);
                    int flag=0;//设置 flag 变量判断前后是否有空闲内存块。
                    //前部为空
                    if(memory_use.get(j-1)==-1){
                        flag=flag+1;
                    }
                    //后为空
                    if(j+1<memory_use.size() && memory_use.get(j+1)==-1){
                        flag=flag+2;
                    }
                    if(flag == 1){
                        // 前空后非空，合并前一个
                        memory_use.remove(j);
                        memory_space.set(j-1,memory_space.get(j-1)+memory_space.get(j));
                        memory_space.remove(j);
                    }
                    else if(flag == 2){
                        // 前非空后空，合并后一个
                        memory_use.remove(j);
                        memory_space.set(j+1,memory_space.get(j+1)+memory_space.get(j));
                        memory_space.remove(j);
                    }
                    else if(flag == 3){
                        //前后都空，合并前后两个
                        memory_use.remove(j);
                        memory_use.remove(j);
                        memory_space.set(j-1,memory_space.get(j+1)+memory_space.get(j-1)+memory_space.get(j));
                        memory_space.remove(j);
                        memory_space.remove(j);
                    }
                    break;
                }
            }
        }
       // 显示CPU此时的运行状态
        public void showCPU(){
            if(cpu[1]!=-1){
                running_l1.setText(cpu[1]+"号进程");
            }
            else{
                running_l1.setText("无运行进程");
            }
            if(cpu[2]!=-1){
                running_l2.setText(cpu[2]+"号进程");
            }
            else{
                running_l2.setText("无运行进程");
            }
        }
       // 显示此时进程运行信息和此时内存占用信息
        public void showTable(){
            // 内存分配刷新
            DefaultTableModel memoryTableModel =new DefaultTableModel(new String[]{"基址","空间","分配情况"},0);
            memoryTableModel.addRow(new Object[]{0,30,"系统占用区"});
            int sum=30;
            for(int i=1;i<memory_space.size();i++){
                if(memory_use.get(i) == -1){
                    memoryTableModel.addRow(new Object[]{sum,memory_space.get(i),"未分配"});
                }
                else{
                    memoryTableModel.addRow(new Object[]{sum,memory_space.get(i),"进程"+memory_use.get(i)+"占用"});
                }
                sum=sum+memory_space.get(i);
            }
            memory_t.setModel(memoryTableModel);
            for(int i=0;i<memory_space.size();i++){
                memory_t.setRowHeight(i,memory_space.get(i));
            }
        }
        //显示每个队列此时的状况
         //       显示进程信息表
        public void showQueue(JLabel jl,int[] arr){
            String str="";
            for(int i=0;i<arr[10];i++){
                str=str+"->"+arr[i];
            }
            if(str.equals("")){
                str="队列为空";
            }
            jl.setText(str);
        }
//展示进程信息表
        public void showProcess(){
            firstTableModel.setRowCount(0);
            for(int i=0;i<num;i++){
                firstTableModel.addRow(new Object[]{i,process[i].get_time(),process[i].get_priority(),process[i].get_state(),process[i].get_properties(),process[i].get_size()});
            }
            process_t.setModel(firstTableModel);
            process_t.setRowHeight(25);
        }

        //给按钮加上操作
        @Override
        public void actionPerformed(ActionEvent e) {
            //独立进程按钮
            if(e.getSource()==independent_b){
                former_t.setText("独立进程");
                latter_t.setText("独立进程");
            }
            //同步进程按钮
            else if (e.getSource()==synchronization_b) {
                former_t.setText("进程前趋:");
                latter_t.setText("进程后继:");
            }
            //添加进程
            else if (e.getSource()==add_b) {
                int time = Integer.parseInt(runtime_t.getText());
                int priority = Integer.parseInt(priority_t.getText());
                String state = "未开始";
                String properties = latter_t.getText();
                if(former_t.getText().length()>5){
                    properties = former_t.getText();
                }
                int size = Integer.parseInt(size_t.getText());
                process[num]=new Process(num,time,priority,state,properties,size);
                num++;
            }
            //结束添加，显示进程信息表
            else if(e.getSource()==finish_b){
                showProcess();
            }
            //进程开始
            else if(e.getSource()==start_b){
                toReserve();
                showQueue(reserve_l2,reserve);
            }
            else if(e.getSource()==next_b){
                CPURun();
                //进入就绪队列
                while(true){
                    //判断阻塞队列能否回到就绪队列
                    if(block[10]!=0){

                        for(int i=0;i<block[10];i++){
                            if (process[process[block[i]].get_former()].get_state().equals("已结束")){
                                blockToReady(i);System.out.println(block[i]+"能够回到");
                                i--;
                            }
                        }
                    }
                    //判断后备队列能否进入就绪队列
                    if(ready[10]+pending[10]+block[10]<3&&reserve[10]>0){
                        reserveToReady();
                    }
                    else{
                        break;
                    }
                }
                //进入cpu
                sortQueue(ready);//按优先级排序
                for(int i=0;i<ready[10];i++){
                    if(process[ready[i]].get_former()==-1||process[process[ready[i]].get_former()].get_state().equals("已结束")){
                        if(cpu[0]==3||cpu[0]==1){
                            readyToCPU(1);
                        }
                        else if(cpu[0]==2){
                            readyToCPU(2);
                        }
                        else{
                            for(int j=1;j<3;j++){
                                if(process[ready[i]].get_priority()>process[cpu[j]].get_priority()){
                                    readyToCPU(j);
                                    break;
                                }
                            }
                        }
                    }
                    else{
                        readyToBlock();
                    }
                }
                //展示各队列
                showQueue(reserve_l2,reserve);
                showQueue(ready_l2,ready);
                showQueue(block_l2,block);
                showQueue(pending_l2,pending);
                //展示cpu
                showCPU();
                //展示内存分配
                showTable();
                //刷新进程信息
                showProcess();
            }
            else if(e.getSource()==pending_b){
                int n= Integer.parseInt(ID_t.getText());
                ready[10]--;
                for(int i=0;i<ready[10];i++){
                    if(ready[i]==n){
                        for(int j=i;j<ready[10];j++){
                            ready[j]=ready[j+1];
                        }break;
                    }
                }
                process[n].set_state("挂起");
                pending[pending[10]]=n;
                pending[10]++;
                ID_t.setText("");
                //显示队列
                showQueue(ready_l2,ready);
                showQueue(pending_l2,pending);
            }}}



