package com.example.database_test

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import com.alibaba.fastjson.JSON
import org.json.JSONObject

class MA2 : AppCompatActivity(), View.OnClickListener{

    private lateinit var text1: TextView
    private lateinit var text2: TextView
    private lateinit var text3: TextView
    private lateinit var btn1: Button
    private lateinit var btn2: Button
    private lateinit var btn3: Button
    private lateinit var btnr: Button

    val oneUserClick = OneUserClick()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ma2)

        text1 = findViewById(R.id.textView21)
        text2 = findViewById(R.id.textView22)
        text3 = findViewById(R.id.textView23)
        btn1 = findViewById(R.id.button21)
        btn2 = findViewById(R.id.button22)
        btn3 = findViewById(R.id.button23)
        btnr = findViewById(R.id.buttonR2)
        btn1.setOnClickListener(this)
        btn2.setOnClickListener(this)
        btn3.setOnClickListener(this)
        btnr.setOnClickListener(this)

        val extraData = intent.getStringExtra("toA2")
        val jsonObject = JSONObject(extraData)
        oneUserClick.c1 = jsonObject.getInt("c1")
        oneUserClick.c2 = jsonObject.getInt("c2")
        oneUserClick.c3 = jsonObject.getInt("c3")

        setClickText()
    }

    override fun onClick(v2: View?) {
        when(v2?.id){
            R.id.button21 -> {
                oneUserClick.c1 += 1
                setClickText()
            }
            R.id.button22 -> {
                oneUserClick.c2 += 1
                setClickText()
            }
            R.id.button23 -> {
                oneUserClick.c3 += 1
                setClickText()
            }
            R.id.buttonR2 -> returnMain()
        }
    }

    private fun returnMain(){
        val data2 = JSON.toJSONString(oneUserClick)
        val intent = Intent()
        intent.putExtra("A2toM", data2)
        setResult(RESULT_OK, intent)
        finish()
    }

    private fun setClickText(){
        text1!!.post {
            text1!!.setText(
                "Click Times: " + oneUserClick.c1.toString()
            )
        }
        text2!!.post {
            text2!!.setText(
                "Click Times: " + oneUserClick.c2.toString()
            )
        }
        text3!!.post {
            text3!!.setText(
                "Click Times: " + oneUserClick.c3.toString()
            )
        }
    }

}