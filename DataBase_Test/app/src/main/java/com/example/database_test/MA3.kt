package com.example.database_test

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView

class MA3 : AppCompatActivity(), View.OnClickListener {

    private lateinit var textT: TextView
    private lateinit var butn1: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ma3)

        val extraData = intent.getStringExtra("toA3")

        textT = findViewById(R.id.table3)
        butn1 = findViewById(R.id.button30)
        butn1.setOnClickListener(this)

        if(extraData!=null) {
            setTable(extraData)
        }
    }

    private fun setTable(msg:String){
        textT!!.post {
            textT!!.setText(
                msg
            )
        }
    }

    private fun returnM(){
        finish()
    }

    override fun onClick(v3: View?) {
        when(v3?.id){
            R.id.button30 -> returnM()
        }
    }
}