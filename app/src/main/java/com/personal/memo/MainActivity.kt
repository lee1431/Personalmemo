package com.personal.memo

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var memoEditText: EditText
    private lateinit var countTextView: TextView
    private val prefsName = "personal_memo_prefs"
    private val keyMemo = "saved_memo_text"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 메인 세로 레이아웃
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 24, 32, 24)
        }

        // 상단 툴바 (글자 수 + 복사/지우기 버튼)
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        countTextView = TextView(this).apply {
            textSize = 14f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val copyButton = Button(this).apply {
            text = "복사"
            setOnClickListener {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("memo", memoEditText.text.toString()))
                Toast.makeText(this@MainActivity, "클립보드에 복사되었습니다.", Toast.LENGTH_SHORT).show()
            }
        }

        val clearButton = Button(this).apply {
            text = "지우기"
            setOnClickListener {
                memoEditText.setText("")
                saveMemo("")
                Toast.makeText(this@MainActivity, "메모를 비웠습니다.", Toast.LENGTH_SHORT).show()
            }
        }

        topBar.addView(countTextView)
        topBar.addView(copyButton)
        topBar.addView(clearButton)

        // 메모 입력창
        memoEditText = EditText(this).apply {
            hint = "여기에 메모를 입력하세요..."
            gravity = Gravity.TOP or Gravity.START
            textSize = 16f
            background = null
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            ).apply {
                topMargin = 16
            }
        }

        rootLayout.addView(topBar)
        rootLayout.addView(memoEditText)
        setContentView(rootLayout)

        // 저장된 메모 불러오기
        val prefs = getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        val savedText = prefs.getString(keyMemo, "") ?: ""
        memoEditText.setText(savedText)
        updateCharCount(savedText.length)

        // 입력할 때마다 자동 저장 및 글자 수 갱신
        memoEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val text = s?.toString() ?: ""
                saveMemo(text)
                updateCharCount(text.length)
            }
        })
    }

    private fun saveMemo(text: String) {
        getSharedPreferences(prefsName, Context.MODE_PRIVATE)
            .edit()
            .putString(keyMemo, text)
            .apply()
    }

    private fun updateCharCount(length: Int) {
        countTextView.text = "글자 수: ${length}자"
    }
}
