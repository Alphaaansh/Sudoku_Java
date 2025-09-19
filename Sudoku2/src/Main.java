import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.Timer;

public class Main {
    public static void main(String[] args) {
        new LoginPage();
    }
}


class LoginPage extends JFrame {
    private Map<String, String> users = new HashMap<>();

    public LoginPage() {
        users.put("admin", "123"); // default user

        setTitle("Sudoku Login");
        setSize(400, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridBagLayout());

        JLabel userLabel = new JLabel("Username:");
        JTextField userField = new JTextField(15);
        JLabel passLabel = new JLabel("Password:");
        JPasswordField passField = new JPasswordField(15);
        JButton loginBtn = new JButton("Login");
        JButton registerBtn = new JButton("Register");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);

        gbc.gridx = 0; gbc.gridy = 0; add(userLabel, gbc);
        gbc.gridx = 1; add(userField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; add(passLabel, gbc);
        gbc.gridx = 1; add(passField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; add(loginBtn, gbc);
        gbc.gridx = 1; add(registerBtn, gbc);

        loginBtn.addActionListener(e -> {
            String user = userField.getText();
            String pass = new String(passField.getPassword());
            if(users.containsKey(user) && users.get(user).equals(pass)) {
                JOptionPane.showMessageDialog(this, "Login Successful!");
                new SudokuGame(user);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password.");
            }
        });

        registerBtn.addActionListener(e -> {
            String user = userField.getText();
            String pass = new String(passField.getPassword());
            if(users.containsKey(user)) {
                JOptionPane.showMessageDialog(this, "Username already exists!");
            } else {
                users.put(user, pass);
                JOptionPane.showMessageDialog(this, "Registered successfully!");
            }
        });

        setVisible(true);
    }
}


class SudokuGenerator {
    private int[][] board = new int[9][9];
    private int[][] fullBoard = new int[9][9];
    private Random rand = new Random();

    public SudokuGenerator(String level) {
        generateFullBoard();
        removeNumbers(level);
    }

    public int[][] getBoard() { return board; }
    public int[][] getFullSolution() { return fullBoard; }

    private void generateFullBoard() {
        solveBoard();
        for(int i=0;i<9;i++)
            System.arraycopy(board[i],0,fullBoard[i],0,9);
    }

    private boolean isSafe(int row,int col,int num){
        for(int i=0;i<9;i++){
            if(board[row][i]==num || board[i][col]==num) return false;
        }
        int startRow=row-row%3, startCol=col-col%3;
        for(int i=0;i<3;i++)
            for(int j=0;j<3;j++)
                if(board[startRow+i][startCol+j]==num) return false;
        return true;
    }

    private boolean solveBoard(){
        for(int row=0;row<9;row++){
            for(int col=0;col<9;col++){
                if(board[row][col]==0){
                    List<Integer> nums=new ArrayList<>();
                    for(int i=1;i<=9;i++) nums.add(i);
                    Collections.shuffle(nums);
                    for(int num:nums){
                        if(isSafe(row,col,num)){
                            board[row][col]=num;
                            if(solveBoard()) return true;
                            board[row][col]=0;
                        }
                    }
                    return false;
                }
            }
        }
        return true;
    }

    private void removeNumbers(String level){
        int remove;
        switch(level){
            case "Easy": remove=30; break;
            case "Medium": remove=40; break;
            case "Hard": remove=50; break;
            default: remove=30;
        }
        for(int i=0;i<remove;i++){
            int r=rand.nextInt(9);
            int c=rand.nextInt(9);
            board[r][c]=0;
        }
    }
}


class SudokuGame extends JFrame {
    private JTextField[][] cells = new JTextField[9][9];
    private int[][] solution = new int[9][9];
    private int hints = 3;
    private JLabel hintLabel,timerLabel;
    private int seconds=0;
    private Timer timer;
    private String username;
    private String level;

    public SudokuGame(String username){
        this.username=username;
        setTitle("Sudoku - Player: "+username);
        setSize(700,700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        selectLevelAndStart();
        setVisible(true);
    }

    private void selectLevelAndStart(){
        String[] levels={"Easy","Medium","Hard"};
        level=(String)JOptionPane.showInputDialog(this,"Select Difficulty","Difficulty",JOptionPane.QUESTION_MESSAGE,null,levels,levels[0]);
        if(level==null) level="Easy";
        startGame();
    }

    private void startGame(){
        if(timer!=null) timer.cancel();
        seconds=0;
        hints=3;

        SudokuGenerator generator=new SudokuGenerator(level);
        int[][] board=generator.getBoard();
        int[][] fullSolution=generator.getFullSolution();
        for(int i=0;i<9;i++)
            System.arraycopy(fullSolution[i],0,solution[i],0,9);

        if(getContentPane()!=null) getContentPane().removeAll();

        JPanel gridPanel=new JPanel(new GridLayout(9,9));
        for(int i=0;i<9;i++){
            for(int j=0;j<9;j++){
                JTextField cell=new JTextField();
                cell.setHorizontalAlignment(JTextField.CENTER);
                cell.setFont(new Font("Arial",Font.BOLD,20));

                // Borders for 3x3 blocks
                int top=(i%3==0)?3:1;
                int left=(j%3==0)?3:1;
                int bottom=(i==8)?3:1;
                int right=(j==8)?3:1;
                cell.setBorder(new MatteBorder(top,left,bottom,right,Color.BLACK));

                if(board[i][j]!=0){
                    cell.setText(""+board[i][j]);
                    cell.setEditable(false);
                    cell.setBackground(new Color(200,200,200));
                } else {
                    int r=i,c=j;
                    cell.addKeyListener(new KeyAdapter(){
                        public void keyReleased(KeyEvent e){
                            String text=cell.getText();
                            if(text.matches("[1-9]")){
                                int num=Integer.parseInt(text);
                                if(num!=solution[r][c]){
                                    cell.setBackground(new Color(255,100,100));
                                } else {
                                    cell.setBackground(Color.WHITE);
                                }
                            } else {
                                cell.setText("");
                            }
                        }
                    });
                    cell.addFocusListener(new FocusAdapter(){
                        public void focusGained(FocusEvent e){ highlightRowCol(r,c,new Color(200,230,250)); }
                        public void focusLost(FocusEvent e){ clearHighlight(); }
                    });
                }
                cells[i][j]=cell;
                gridPanel.add(cell);
            }
        }

        JPanel bottomPanel=new JPanel();
        JButton hintBtn=new JButton("Hint ("+hints+")");
        JButton newGameBtn=new JButton("New Game");
        hintLabel=new JLabel("Hints left: "+hints);
        timerLabel=new JLabel("Time: 0s");
        bottomPanel.add(hintBtn);
        bottomPanel.add(newGameBtn);
        bottomPanel.add(hintLabel);
        bottomPanel.add(timerLabel);

        hintBtn.addActionListener(e -> useHint());
        newGameBtn.addActionListener(e -> selectLevelAndStart());

        add(gridPanel,BorderLayout.CENTER);
        add(bottomPanel,BorderLayout.SOUTH);

        revalidate();
        repaint();
        startTimer();
    }

    private void highlightRowCol(int row,int col,Color color){
        for(int i=0;i<9;i++){
            if(cells[row][i].isEditable()) cells[row][i].setBackground(color);
            if(cells[i][col].isEditable()) cells[i][col].setBackground(color);
        }
    }

    private void clearHighlight(){
        for(int i=0;i<9;i++)
            for(int j=0;j<9;j++)
                if(cells[i][j].isEditable()){
                    cells[i][j].setBackground(((i/3+j/3)%2==0)?new Color(220,220,220):Color.WHITE);
                }
    }

    private void useHint(){
        if(hints==0) return;
        for(int i=0;i<9;i++){
            for(int j=0;j<9;j++){
                if(cells[i][j].getText().isEmpty()){
                    cells[i][j].setText(""+solution[i][j]);
                    hints--;
                    hintLabel.setText("Hints left: "+hints);
                    return;
                }
            }
        }
    }

    private void startTimer(){
        timer=new Timer();
        timer.scheduleAtFixedRate(new TimerTask(){
            public void run(){
                seconds++;
                SwingUtilities.invokeLater(()->timerLabel.setText("Time: "+seconds+"s"));
            }
        },1000,1000);
    }
}
