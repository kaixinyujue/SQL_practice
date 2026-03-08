package com.example.database_test

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Button


import android.widget.EditText
import android.widget.TextView
import com.alibaba.fastjson.JSON
import org.json.JSONObject
import java.io.PrintStream
import java.net.Socket
import java.security.MessageDigest
import java.util.*

class MainActivity : AppCompatActivity(), View.OnClickListener {

    private lateinit var text_msg: TextView
    private lateinit var usernameText: EditText
    private lateinit var passwordText: EditText
    private lateinit var btn0: Button

    var username = "username"
    var password = "password"
    val oneUserClick = OneUserClick()
    var strtoServer = "toServer"
    var strfromServer = "fromServer"
    var isReceive = false
    var toprocess = 0
    var debugStr = ""
//    val map0: HashMap<String, String> = HashMap<String,String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

//        oneUserClick.password = toHexStr(MessageDigest.getInstance("SHA-1").digest("123456".toByteArray()))
//        val value0 = JSON.toJSONString(oneUserClick)
//        map0.put("root",value0)

        text_msg = findViewById(R.id.textView2)
        usernameText = findViewById(R.id.usernameText)
        passwordText = findViewById(R.id.passwordText)
        btn0 = findViewById(R.id.button00)
        btn0.setOnClickListener(this)

    }

    override fun onResume() {
        super.onResume()
        setText2("")
        usernameText.setText("")
        passwordText.setText("")
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?){
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            1 -> if (resultCode == RESULT_OK) {
                val returnedData = data?.getStringExtra("A2toM")
                val jsonObject = JSONObject(returnedData)

                val socketdataAs = SocketData_AS()
                socketdataAs.username = username
                socketdataAs.password = password
                socketdataAs.step = 2
                socketdataAs.c1 = jsonObject.getInt("c1")
                socketdataAs.c2 = jsonObject.getInt("c2")
                socketdataAs.c3 = jsonObject.getInt("c3")
                socketdataAs.isPass = true
                socketdataAs.rootUse = "rootUse"
                strtoServer = JSON.toJSONString(socketdataAs)
                isReceive = false
                toprocess = 3
                val communicationThread = CommunicationThread()
                communicationThread.start()
            }
        }
    }

    override fun onClick(v0: View) {
        when(v0.id){
            R.id.button00 -> {
                click00()
            }
        }
    }

    private fun click00(){
        val in1 = usernameText.text.toString()
        val in2 = passwordText.text.toString()

        var couldIn = true
        if(!pdhf(in1,in2)){
            couldIn = false
            setText2("输入字符范围为 0-9,a-z,A-Z,_")
        }
        else if(in1.length<1 || in2.length<1){
            couldIn = false
            setText2("输入不能为空")
        }


        if(couldIn){
            username = in1
            password = toHexStr(MessageDigest.getInstance("SHA-1").digest(in2.toByteArray()))

            if(username == "root"){
                val socketdataAs = SocketData_AS()
                socketdataAs.username = username
                socketdataAs.password = password
                socketdataAs.step = 0
                socketdataAs.c1 = 0
                socketdataAs.c2 = 0
                socketdataAs.c3 = 0
                socketdataAs.isPass = false
                socketdataAs.rootUse = "rootUse"
                strtoServer = JSON.toJSONString(socketdataAs)
                isReceive = false
                toprocess = 2
                val communicationThread = CommunicationThread()
                communicationThread.start()
            }
            else{
                val socketdataAs = SocketData_AS()
                socketdataAs.username = username
                socketdataAs.password = password
                socketdataAs.step = 1
                socketdataAs.c1 = 0
                socketdataAs.c2 = 0
                socketdataAs.c3 = 0
                socketdataAs.isPass = false
                socketdataAs.rootUse = "rootUse"
                strtoServer = JSON.toJSONString(socketdataAs)
                isReceive = false
                toprocess = 1
                val communicationThread = CommunicationThread()
                communicationThread.start()
            }

        }

    }

    private fun pdhf(s1:String, s2:String): Boolean {
        var k = true
        for(i in s1){
            if(!((i>='a'&&i<='z')||(i>'A'&&i<='Z')||(i>='0'&&i<='9')||(i=='_'))){
                k = false
                break
            }
        }
        if(k){
            for(i in s2){
                if(!((i>='a'&&i<='z')||(i>'A'&&i<='Z')||(i>='0'&&i<='9')||(i=='_'))){
                    k = false
                    break
                }
            }
        }
        return k
    }

    private fun toA2(){
        val data = JSON.toJSONString(oneUserClick)
        val intent = Intent(this, MA2::class.java)
        intent.putExtra("toA2", data)
        startActivityForResult(intent, 1)
    }

    private fun toA3(rootUse:String){
        var sto3 = "用户名    c1  c2  c3\n"
        var ifCanToA3 = false
        val le = rootUse.length
        var ii = 0
        var f = 0
        var r = 0
        try {
            while (ii < le) {
                if (rootUse[ii] == '@') {
                    r = ii
                    val strSingal = rootUse.substring(f, r)
                    val jsobSingal = JSONObject(strSingal)
                    val usna = jsobSingal.getString("username0w0")
                    val tc1 = jsobSingal.getInt("c001")
                    val tc2 = jsobSingal.getInt("c002")
                    val tc3 = jsobSingal.getInt("c003")
                    sto3 += "$usna    $tc1  $tc2  $tc3\n"
                    f = r + 1
                }
                ii++
            }
            ifCanToA3 = true
        }
        catch (e:Exception){
            setDbS("@5"+e.toString())
            setDbS(rootUse)
        }
        if(ifCanToA3) {
            val intent = Intent(this, MA3::class.java)
            intent.putExtra("toA3", sto3)
            startActivity(intent)
        }
    }

    fun toHexStr(byteArray: ByteArray) =
        with(StringBuilder()) {
            byteArray.forEach {
                val hex = it.toInt() and (0xFF)
                val hexStr = Integer.toHexString(hex)
                if (hexStr.length == 1) append("0").append(hexStr)
                else append(hexStr)
            }
            toString()
        }


    private fun setText2(logtext:String){
        text_msg!!.post {
            text_msg!!.setText(
                logtext
            )
        }
    }


    private fun setDbS(mmm:String){
        debugStr += mmm + "\n"
        runOnUiThread {
            setText2(debugStr)
        }
    }

    private inner class CommunicationThread():Thread(){
        val serverIp = "120.78.88.101"
        val serverPort = 8066  // 服务器端口号
        override fun run(){
            try{
                val client = Socket(serverIp, serverPort) // 连接服务器
                val sendToServer =
                    PrintStream(client.getOutputStream())//创建一个向服务器传送数据的printstream类的实例叫SendtoServer，里面是流的参数
                val recieveFromServer = Scanner(client.getInputStream())//接受服务器数据的流
                sendToServer.println(strtoServer)
//                setDbS("strtoServer:"+strtoServer)
                if(toprocess==1 || toprocess==2) {
                    while (true) {
                        if (recieveFromServer.hasNext()) {
                            strfromServer = recieveFromServer.next()
                            isReceive = true
                            break
                        }
                    }
                }
            }
            catch (e:Exception){
                setDbS("@1" + e.toString())
            }
            try {
                if (toprocess == 1 && isReceive) {
                    val jsobS = JSONObject(strfromServer)
                    val isRight = jsobS.getBoolean("isPass")
                    if (isRight) {
                        oneUserClick.c1 = jsobS.getInt("c1")
                        oneUserClick.c2 = jsobS.getInt("c2")
                        oneUserClick.c3 = jsobS.getInt("c3")
                        runOnUiThread {
                            toA2()
                        }
                    } else {
                        runOnUiThread {
                            setText2("密码错误")
                        }
                    }
                } else if (toprocess == 2 && isReceive) { //root
                    var rootUse = "rootUse"
                    var ifCan = false
                    try {
                        val jsobRs = JSONObject(strfromServer)
                        rootUse = jsobRs.getString("rootUse")
                        ifCan = jsobRs.getBoolean("isPass")
                    }
                    catch(e:Exception){
                        setDbS("@3"+e.toString())
                        setDbS(strfromServer)
                    }
                    if(ifCan) {
                        runOnUiThread {
                            toA3(rootUse)
                        }
                    }
                    else{
                        runOnUiThread {
                            setText2("密码错误")
                        }
                    }
                }
            }
            catch (e:Exception){
                setDbS("@2" + e.toString())
                setDbS(strfromServer)
            }
        }
    }


}