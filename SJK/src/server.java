import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;

import java.io.IOException;
import java.io.PrintStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.*;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class server {

    public static boolean isJSON(String str) { //判断某个字符串是否为JSON
        boolean result = false;
        try {
            Object obj = JSON.parse(str);
            result = true;
        } catch (Exception e) {
            result = false;
        }
        return result;
    }

    static class ExeClientThread implements  Runnable{ //每一个用户对应一个可执行线程
        private Socket ClientSocket; //该用户对应的Socket类
        ExeClientThread(Socket ClientSocket){
            this.ClientSocket=ClientSocket;
        }
        @Override
        public void run() {
            try {
                System.out.println("new thread");
                PrintStream SendToClient = new PrintStream(ClientSocket.getOutputStream());//Socket.getOutputStream类：得到的是一个输出流，服务端的Socket对象上的getOutputStream方法得到的输出流其实就是发送给客户端的数据。
                Scanner ReceiveFromClient = new Scanner(ClientSocket.getInputStream());//client.getInputStream类：到一个输入流，服务端的Socket对象上的getInputStream方法得到输入流其实就是从客户端发回的数据。
                if(ReceiveFromClient.hasNext()) {
                    String DataText = ReceiveFromClient.next(); //JSON字符串
                    System.out.println("test if hasNext");
                    if(isJSON(DataText)) {
                        System.out.println(DataText);
//                        SocketData_AS socketData_AS = JSON.parseObject(DataText,SocketData_AS.class);
                        JSONObject jsonObject = JSON.parseObject(DataText);
                        SocketData_AS socketData_AS = new SocketData_AS();
                        socketData_AS.username = jsonObject.getString("username");
                        socketData_AS.password = jsonObject.getString("password");
                        socketData_AS.rootUse = jsonObject.getString("rootUse");
                        socketData_AS.c1 = jsonObject.getIntValue("c1");
                        socketData_AS.c2 = jsonObject.getIntValue("c2");
                        socketData_AS.c3 = jsonObject.getIntValue("c3");
                        socketData_AS.step = jsonObject.getIntValue("step");
                        socketData_AS.isPass = jsonObject.getBoolean("isPass");
                        String toApp = "toApp";
                        boolean ifSend = true;
                        if(socketData_AS.username.equals("root")){
                            String selP = getPassResult(socketData_AS.username);
                            if(selP.equals(socketData_AS.password)){
                                socketData_AS.isPass = true;
                                String tmproot = "";
                                int allid[] = getAllId();
                                int i = 0;
                                while (allid[i]!=0){
                                    SingalUser su = new SingalUser();
                                    String una = getNameResult(allid[i]);
                                    su.username0w0 = una;
                                    su.c001 = seU_B(allid[i], 1);
                                    su.c002 = seU_B(allid[i], 2);
                                    su.c003 = seU_B(allid[i], 3);
                                    tmproot += JSON.toJSONString(su) + "@";
                                    i++;
                                }
                                socketData_AS.rootUse = tmproot;
                                toApp = JSON.toJSONString(socketData_AS);
                            }
                            else{
                                socketData_AS.isPass = false;
                                socketData_AS.c1 = 0;
                                socketData_AS.c2 = 0;
                                socketData_AS.c3 = 0;
                                socketData_AS.rootUse = "rootUse";
                                toApp = JSON.toJSONString(socketData_AS);
                            }
                        }
                        else {
                            if (socketData_AS.step == 1) {  //登录
                                System.out.println("not root");
                                boolean isNotNull = getIfNull(socketData_AS.username);
                                if (isNotNull) {
                                    String selP = getPassResult(socketData_AS.username);
                                    if (selP.equals(socketData_AS.password)) { //密码正确
                                        socketData_AS.isPass = true;
                                        int selId = getIdResult(socketData_AS.username);
                                        socketData_AS.c1 = seU_B(selId,1);
                                        socketData_AS.c2 = seU_B(selId,2);
                                        socketData_AS.c3 = seU_B(selId,3);
                                        socketData_AS.rootUse = "rootUse";
                                        toApp = JSON.toJSONString(socketData_AS);
                                    } else {  //密码错误
                                        socketData_AS.isPass = false;
                                        socketData_AS.c1 = 0;
                                        socketData_AS.c2 = 0;
                                        socketData_AS.c3 = 0;
                                        socketData_AS.rootUse = "rootUse";
                                        toApp = JSON.toJSONString(socketData_AS);
                                    }
                                } else { //新用户
                                    socketData_AS.isPass = true;
                                    socketData_AS.c1 = 0;
                                    socketData_AS.c2 = 0;
                                    socketData_AS.c3 = 0;
                                    socketData_AS.rootUse = "rootUse";
                                    insertNewUser(socketData_AS.username, socketData_AS.password);
                                    int selNid = getIdResult(socketData_AS.username);
                                    inU_B(selNid,0,0,0);
                                    toApp = JSON.toJSONString(socketData_AS);
                                    System.out.println("发给APP的str：");
                                    System.out.println(toApp);
                                }

                            } else if (socketData_AS.step == 2) {  //回调
                                ifSend = false;
                                int sel2id = getIdResult(socketData_AS.username);
                                upU_B(sel2id, socketData_AS.c1, socketData_AS.c2, socketData_AS.c3);
                            }
                            else{  //未知不通过
                                socketData_AS.isPass = false;
                                socketData_AS.c1 = 0;
                                socketData_AS.c2 = 0;
                                socketData_AS.c3 = 0;
                                socketData_AS.rootUse = "rootUse";
                                toApp = JSON.toJSONString(socketData_AS);
                            }
                        }
                        if(ifSend) {
                            SendToClient.println(toApp);
                        }
                    }else{
                        System.out.println("__[JSON:illegal]__");
                    }
                }
                /*关闭输入输出流以及Socket，断开连接*/
                if(SendToClient!=null)
                    SendToClient.close();
                if(ReceiveFromClient!=null)
                    ReceiveFromClient.close();
                if(ClientSocket!=null)
                    ClientSocket.close();

            } catch (IOException e) {
                e.printStackTrace();
            } catch (SQLException e) {
                e.printStackTrace();
            } catch (ClassNotFoundException e) {
                e.printStackTrace();
            } catch (Exception e) {
                e.printStackTrace();
            }

        }
    }

    private static String getPassResult(String un) throws ClassNotFoundException, SQLException {
        String sp = "";

        Connection ConToSql;//jdbc驱动
        String driver="com.mysql.cj.jdbc.Driver";
        String url="jdbc:mysql://localhost:3306/mydb?useUnicode=true&useJDBCCompliantTimezoneShift=true&useLegacyDatetimeCode=false&serverTimezone=UTC&characterEncoding=UTF8";
        String user="root";
        String password="a01ea34d93b63032";
        Class.forName(driver);//注册JDBC驱动程序
        ConToSql = DriverManager.getConnection(url, user, password);//建立连接
        if (!ConToSql.isClosed()) {
            System.out.println(un + "数据库连接成功(查询)\n");
        }
        String SELECT_PassWord = "SELECT userPasswordHash FROM users WHERE userName = '" + un + "'";
        ConToSql.setAutoCommit(true);
        PreparedStatement preparedStatement = ConToSql.prepareCall(SELECT_PassWord); //执行查询结果并且返回结果集
        ResultSet resultSet = preparedStatement.executeQuery();
        while (resultSet.next()){
            sp = resultSet.getString("userPasswordHash");
        }

        return sp;
    }

    private static boolean getIfNull(String un) throws ClassNotFoundException, SQLException {
        boolean k = false;
        Connection ConToSql;//jdbc驱动
        String driver="com.mysql.cj.jdbc.Driver";
        String url="jdbc:mysql://localhost:3306/mydb?useUnicode=true&useJDBCCompliantTimezoneShift=true&useLegacyDatetimeCode=false&serverTimezone=UTC&characterEncoding=UTF8";
        String user="root";
        String password="a01ea34d93b63032";
        Class.forName(driver);//注册JDBC驱动程序
        ConToSql = DriverManager.getConnection(url, user, password);//建立连接
        if (!ConToSql.isClosed()) {
            System.out.println(un + "数据库连接成功(查询)\n");
        }
        String SELECT_PassWord = "SELECT userid FROM users WHERE userName = '" + un + "'";
        ConToSql.setAutoCommit(true);
        PreparedStatement preparedStatement = ConToSql.prepareCall(SELECT_PassWord); //执行查询结果并且返回结果集
        ResultSet resultSet = preparedStatement.executeQuery();
        while (resultSet.next()){
            k = true;
        }

        return k;
    }


    private static int getIdResult(String un) throws ClassNotFoundException, SQLException {
        int id = 0;
        Connection ConToSql;//jdbc驱动
        String driver="com.mysql.cj.jdbc.Driver";
        String url="jdbc:mysql://localhost:3306/mydb?useUnicode=true&useJDBCCompliantTimezoneShift=true&useLegacyDatetimeCode=false&serverTimezone=UTC&characterEncoding=UTF8";
        String user="root";
        String password="a01ea34d93b63032";
        Class.forName(driver);//注册JDBC驱动程序
        ConToSql = DriverManager.getConnection(url, user, password);//建立连接
        if (!ConToSql.isClosed()) {
            System.out.println(un + "数据库连接成功(查询)\n");
        }
        String SELECT_PassWord = "SELECT userid FROM users WHERE userName = '" + un + "'";
        ConToSql.setAutoCommit(true);
        PreparedStatement preparedStatement = ConToSql.prepareCall(SELECT_PassWord); //执行查询结果并且返回结果集
        ResultSet resultSet = preparedStatement.executeQuery();
        while (resultSet.next()){
            id = resultSet.getInt("userid");
        }

        return id;
    }


    private static String getNameResult(int unid) throws ClassNotFoundException, SQLException {
        String na = "";

        Connection ConToSql;//jdbc驱动
        String driver="com.mysql.cj.jdbc.Driver";
        String url="jdbc:mysql://localhost:3306/mydb?useUnicode=true&useJDBCCompliantTimezoneShift=true&useLegacyDatetimeCode=false&serverTimezone=UTC&characterEncoding=UTF8";
        String user="root";
        String password="a01ea34d93b63032";
        Class.forName(driver);//注册JDBC驱动程序
        ConToSql = DriverManager.getConnection(url, user, password);//建立连接
        if (!ConToSql.isClosed()) {
            System.out.println(unid + "数据库连接成功(查询)\n");
        }
        String SELECT_Name = "SELECT userName FROM users WHERE userid = " + unid ;
        ConToSql.setAutoCommit(true);
        PreparedStatement preparedStatement = ConToSql.prepareCall(SELECT_Name); //执行查询结果并且返回结果集
        ResultSet resultSet = preparedStatement.executeQuery();
        while (resultSet.next()){
            na = resultSet.getString("userName");
        }

        return na;
    }


    private static void insertNewUser(String un, String pw) throws ClassNotFoundException, SQLException { //插入新用户
        Connection ConToSql;//jdbc驱动
        String driver="com.mysql.cj.jdbc.Driver";
        String url="jdbc:mysql://localhost:3306/mydb?useUnicode=true&useJDBCCompliantTimezoneShift=true&useLegacyDatetimeCode=false&serverTimezone=UTC&characterEncoding=UTF8";
        String user="root";
        String password="a01ea34d93b63032";
        Class.forName(driver);//注册JDBC驱动程序
        ConToSql = DriverManager.getConnection(url, user, password);//建立连接
        if (!ConToSql.isClosed()) {
            System.out.println(un + ":数据库连接成功(插入)\n");
        }
        String Select_MaxId = "SELECT MAX(userid) FROM users"; //查最大的id
        PreparedStatement preparedStatement0 = ConToSql.prepareCall(Select_MaxId); //执行查询结果并且返回结果集
        ResultSet resultSet0 = preparedStatement0.executeQuery();
        int id = 0;
        while (resultSet0.next()){
            id = resultSet0.getInt("MAX(userid)");
        }
        id += 1;
        String INSERT_user = "INSERT INTO users (userid, userName, userPasswordHash) VALUES(" + id + ",'" + un + "','" + pw + "')";
        PreparedStatement preparedStatement = ConToSql.prepareStatement(INSERT_user);
        preparedStatement.executeUpdate();
    }


    private static int seU_B(int unid, int cid) throws ClassNotFoundException, SQLException { //读取敲击次数
        int ct = 0;
        Connection ConToSql;//jdbc驱动
        String driver="com.mysql.cj.jdbc.Driver";
        String url="jdbc:mysql://localhost:3306/mydb?useUnicode=true&useJDBCCompliantTimezoneShift=true&useLegacyDatetimeCode=false&serverTimezone=UTC&characterEncoding=UTF8";
        String user="root";
        String password="a01ea34d93b63032";
        Class.forName(driver);//注册JDBC驱动程序
        ConToSql = DriverManager.getConnection(url, user, password);//建立连接
        if (!ConToSql.isClosed()) {
            System.out.println(unid + ":数据库连接成功(seU_B)\n");
        }

        String SELECT_C = "SELECT clickTimes FROM U_B WHERE users_userid="+unid+" AND button_idbutton="+cid;
        ConToSql.setAutoCommit(true);
        PreparedStatement preparedStatement = ConToSql.prepareCall(SELECT_C); //执行查询结果并且返回结果集
        ResultSet resultSet = preparedStatement.executeQuery();
        while (resultSet.next()){
            ct = resultSet.getInt("clickTimes");
        }

        return ct;
    }


    private static void inU_B(int unid, int c01, int c02, int c03) throws ClassNotFoundException, SQLException { //插入敲击次数
        Connection ConToSql;//jdbc驱动
        String driver="com.mysql.cj.jdbc.Driver";
        String url="jdbc:mysql://localhost:3306/mydb?useUnicode=true&useJDBCCompliantTimezoneShift=true&useLegacyDatetimeCode=false&serverTimezone=UTC&characterEncoding=UTF8";
        String user="root";
        String password="a01ea34d93b63032";
        Class.forName(driver);//注册JDBC驱动程序
        ConToSql = DriverManager.getConnection(url, user, password);//建立连接
        if (!ConToSql.isClosed()) {
            System.out.println(unid + ":数据库连接成功(inU_B)\n");
        }

        String INSERT_c01 = "INSERT INTO U_B (users_userid, button_idbutton, clickTimes) VALUES(" + unid + ",1," + c01 + ")";
        PreparedStatement preparedStatement1 = ConToSql.prepareStatement(INSERT_c01);
        preparedStatement1.executeUpdate();

        String INSERT_c02 = "INSERT INTO U_B (users_userid, button_idbutton, clickTimes) VALUES(" + unid + ",2," + c02 + ")";
        PreparedStatement preparedStatement2 = ConToSql.prepareStatement(INSERT_c02);
        preparedStatement2.executeUpdate();

        String INSERT_c03 = "INSERT INTO U_B (users_userid, button_idbutton, clickTimes) VALUES(" + unid + ",3," + c03 + ")";
        PreparedStatement preparedStatement3 = ConToSql.prepareStatement(INSERT_c03);
        preparedStatement3.executeUpdate();
    }


    private static void upU_B(int unid, int c01, int c02, int c03) throws ClassNotFoundException, SQLException { //更新敲击次数
        Connection ConToSql;//jdbc驱动
        String driver="com.mysql.cj.jdbc.Driver";
        String url="jdbc:mysql://localhost:3306/mydb?useUnicode=true&useJDBCCompliantTimezoneShift=true&useLegacyDatetimeCode=false&serverTimezone=UTC&characterEncoding=UTF8";
        String user="root";
        String password="a01ea34d93b63032";
        Class.forName(driver);//注册JDBC驱动程序
        ConToSql = DriverManager.getConnection(url, user, password);//建立连接
        if (!ConToSql.isClosed()) {
            System.out.println(unid + ":数据库连接成功(upU_B)\n");
        }

        String INSERT_c01 = "UPDATE U_B SET clickTimes="+ c01 +" WHERE users_userid="+unid+" AND button_idbutton = 1";
        PreparedStatement preparedStatement1 = ConToSql.prepareStatement(INSERT_c01);
        preparedStatement1.executeUpdate();

        String INSERT_c02 = "UPDATE U_B SET clickTimes="+ c02 +" WHERE users_userid="+unid+" AND button_idbutton = 2";
        PreparedStatement preparedStatement2 = ConToSql.prepareStatement(INSERT_c02);
        preparedStatement2.executeUpdate();

        String INSERT_c03 = "UPDATE U_B SET clickTimes="+ c03 +" WHERE users_userid="+unid+" AND button_idbutton = 3";
        PreparedStatement preparedStatement3 = ConToSql.prepareStatement(INSERT_c03);
        preparedStatement3.executeUpdate();
    }

    private static int[] getAllId() throws ClassNotFoundException, SQLException {
        int allid[] = new int[65535];
        int i = 0;
        Connection ConToSql;//jdbc驱动
        String driver="com.mysql.cj.jdbc.Driver";
        String url="jdbc:mysql://localhost:3306/mydb?useUnicode=true&useJDBCCompliantTimezoneShift=true&useLegacyDatetimeCode=false&serverTimezone=UTC&characterEncoding=UTF8";
        String user="root";
        String password="a01ea34d93b63032";
        Class.forName(driver);//注册JDBC驱动程序
        ConToSql = DriverManager.getConnection(url, user, password);//建立连接
        if (!ConToSql.isClosed()) {
            System.out.println("数据库连接成功(查询allid)\n");
        }
        String SELECT_PassWord = "SELECT userid FROM users";
        ConToSql.setAutoCommit(true);
        PreparedStatement preparedStatement = ConToSql.prepareCall(SELECT_PassWord); //执行查询结果并且返回结果集
        ResultSet resultSet = preparedStatement.executeQuery();
        while (resultSet.next()){
            allid[i] = resultSet.getInt("userid");
            i++;
        }
        if (i<65535){
            allid[i] = 0;
        }
        return allid;
    }


    public static void main(String[] args) {
        try{
            System.out.println("Sever Start");
            ExecutorService executorService = Executors.newFixedThreadPool(100); //最多同时执行100线程
            ServerSocket serverSocket = new ServerSocket(8066);
            while(true){
                Socket client = serverSocket.accept(); //服务器开启请求监听，该语句将阻塞，直到有用户请求连接
                System.out.println("New witness:"+client.getInetAddress()+":"+client.getPort()+"\n");
                client.setSoTimeout(1000);
                executorService.execute(new ExeClientThread(client)); //进入新的用户进程
            }
        }catch(Exception e){
            e.printStackTrace();
        }
    }
}
