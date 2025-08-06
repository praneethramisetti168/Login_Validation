package textlogin;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Base64;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class Notepad extends JFrame {
    private static final long serialVersionUID = 1L;
    File f = new File("D:\\javacbp\\folder1");
    int ln;
    String Username, Password, Email;

    private static final String ALGORITHM = "AES";
    private static final byte[] keyValue = 
        new byte[] { 'T', 'h', 'e', 'B', 'e', 's', 't', 'S', 'e', 'c', 'r', 'e', 't', 'K', 'e', 'y' };

    public Notepad() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        JPanel northPanel = new JPanel();
        JLabel jLabel1 = new JLabel(".txt Login");
        jLabel1.setFont(new Font("Arial", Font.BOLD, 36));
        northPanel.add(jLabel1);
        add(northPanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridLayout(3, 2));
        JLabel jLabel2 = new JLabel("Username");
        jLabel2.setFont(new Font("Arial", Font.PLAIN, 18));
        final JTextField tfusr = new JTextField(20);
        JLabel jLabel3 = new JLabel("Password");
        jLabel3.setFont(new Font("Arial", Font.PLAIN, 18));
        final JTextField tfpswd = new JTextField(20);
        JLabel jLabel4 = new JLabel("Email");
        jLabel4.setFont(new Font("Arial", Font.PLAIN, 18));
        final JTextField tfmail = new JTextField(20);

        centerPanel.add(jLabel2);
        centerPanel.add(tfusr);
        centerPanel.add(jLabel3);
        centerPanel.add(tfpswd);
        centerPanel.add(jLabel4);
        centerPanel.add(tfmail);
        add(centerPanel, BorderLayout.CENTER);

        JPanel southPanel = new JPanel();
        JButton jButton1 = new JButton("Register");
        JButton jButton2 = new JButton("Login");
        JButton jButton3 = new JButton("Clear All");
        JButton jButton4 = new JButton("Test");

        southPanel.add(jButton1);
        southPanel.add(jButton2);
        southPanel.add(jButton3);
        southPanel.add(jButton4);
        add(southPanel, BorderLayout.SOUTH);

        jButton1.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                createFolder();
                readFile();
                countLines();
                addData(tfusr.getText(), tfpswd.getText(), tfmail.getText());
                if (isValidUsername(tfusr.getText()) && isValidPassword(tfpswd.getText()) && isValidEmail(tfmail.getText())) {
                    JOptionPane.showMessageDialog(null, "Data Registered");
                }
            }
        });

        jButton2.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                createFolder();
                readFile();
                countLines();
                logic(tfusr.getText(), tfpswd.getText());
            }
        });

        jButton3.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                tfusr.setText("");
                tfpswd.setText("");
                tfmail.setText("");
            }
        });

        jButton4.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                createFolder();
                readFile();
                countLines();
                addData("nilesh", "1234", "nil93@gmail.com");
            }
        });

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Notepad Application");
        pack();
        setLocationRelativeTo(null);
    }

    void createFolder() {
        if (!f.exists()) {
            f.mkdirs();
        }
    }

    void readFile() {
        try {
            FileReader fr = new FileReader(f + "\\logins.txt");
            System.out.println("file exists!");
        } catch (FileNotFoundException ex) {
            try {
                FileWriter fw = new FileWriter(f + "\\logins.txt");
                System.out.println("File created");
            } catch (IOException ex1) {
                Logger.getLogger(Notepad.class.getName()).log(Level.SEVERE, null, ex1);
            }
        }
    }

    private boolean isValidUsername(String username) {
        // Check if username is between 8 and 16 characters
        return username.length() >= 8 && username.length() <= 16;
    }

    boolean isValidEmail(String email) {
        // Check if the email contains '@gmail'
        return email.contains("@gmail.com");
    }

    private boolean isValidPassword(String password) {
        // Check if password has at least one uppercase letter, one lowercase letter, and one special character
        boolean hasUppercase = false;
        boolean hasLowercase = false;
        boolean hasSpecialChar = false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                hasUppercase = true;
            } else if (Character.isLowerCase(c)) {
                hasLowercase = true;
            } else if (!Character.isLetterOrDigit(c)) {
                hasSpecialChar = true;
            }
        }
        return hasUppercase && hasLowercase && hasSpecialChar;
    }

    void addData(String usr, String pswd, String mail) {
        try {
            RandomAccessFile raf = new RandomAccessFile(f + "\\logins.txt", "rw");
            for (int i = 0; i < ln; i++) {
                raf.readLine();
            }
            // Validate username
            if (!isValidUsername(usr)) {
                JOptionPane.showMessageDialog(null, "Invalid username! Username should be between 8 and 16 characters and unique.");
                return;
            }
            // Validate password
            if (!isValidPassword(pswd)) {
                JOptionPane.showMessageDialog(null, "Invalid password! Password should have at least one uppercase letter, one lowercase letter, and one special character.");
                return;
            }
            // Validate email
            if (!isValidEmail(mail)) {
                JOptionPane.showMessageDialog(null, "Invalid email! Email should contain '@gmail.com'.");
                return;
            }

            String encryptedPassword = encrypt(pswd);

            // if condition added after video to have no lines on first entry
            if (ln > 0) {
                raf.writeBytes("\r\n");
            }
            raf.writeBytes("Username:" + usr + "\r\n");
            raf.writeBytes("Password:" + encryptedPassword + "\r\n");
            raf.writeBytes("Email:" + mail);
        } catch (FileNotFoundException ex) {
            Logger.getLogger(Notepad.class.getName()).log(Level.SEVERE, null, ex);
        } catch (IOException ex) {
            Logger.getLogger(Notepad.class.getName()).log(Level.SEVERE, null, ex);
        } catch (Exception ex) {
            Logger.getLogger(Notepad.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    void logic(String usr, String pswd) {
        try {
            RandomAccessFile raf = new RandomAccessFile(f + "\\logins.txt", "rw");
            for (int i = 0; i < ln; i += 4) {
                System.out.println("count " + i);
                String forUser = raf.readLine().substring(9);
                String forPswd = decrypt(raf.readLine().substring(9));
                if (usr.equals(forUser) & pswd.equals(forPswd)) {
                    JOptionPane.showMessageDialog(null, "password matched");
                    break;
                } else if (i == (ln - 3)) {
                    JOptionPane.showMessageDialog(null, "incorrect username/password");
                    break;
                }
                for (int k = 1; k <= 2; k++) {
                    raf.readLine();
                }
            }
        } catch (FileNotFoundException ex) {
            Logger.getLogger(Notepad.class.getName()).log(Level.SEVERE, null, ex);
        } catch (IOException ex) {
            Logger.getLogger(Notepad.class.getName()).log(Level.SEVERE, null, ex);
        } catch (Exception ex) {
            Logger.getLogger(Notepad.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    void countLines() {
        try {
            ln = 0;
            RandomAccessFile raf = new RandomAccessFile(f + "\\logins.txt", "rw");
            while (raf.readLine() != null) {
                ln++;
            }
            System.out.println("number of lines:" + ln);
        } catch (FileNotFoundException ex) {
            Logger.getLogger(Notepad.class.getName()).log(Level.SEVERE, null, ex);
        } catch (IOException ex) {
            Logger.getLogger(Notepad.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private static SecretKeySpec generateKey() throws Exception {
        SecretKeySpec key = new SecretKeySpec(keyValue, ALGORITHM);
        return key;
    }

    public static String encrypt(String valueToEnc) throws Exception {
        SecretKeySpec key = generateKey();
        Cipher c = Cipher.getInstance(ALGORITHM);
        c.init(Cipher.ENCRYPT_MODE, key);
        byte[] encValue = c.doFinal(valueToEnc.getBytes());
        String encryptedValue = Base64.getEncoder().encodeToString(encValue);
        return encryptedValue;
    }

    public static String decrypt(String encryptedValue) throws Exception {
        SecretKeySpec key = generateKey();
        Cipher c = Cipher.getInstance(ALGORITHM);
