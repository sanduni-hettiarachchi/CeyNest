package com.example.ceynest

import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class FirstAidGuideActivity : AppCompatActivity() {
    private lateinit var sharedPreferences: SharedPreferences
    private var customGuidesContainer: LinearLayout? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            setContentView(R.layout.activity_first_aid_guide)

            sharedPreferences = getSharedPreferences("FirstAidGuides", MODE_PRIVATE)

        val btnBack = findViewById<ImageButton>(R.id.btnBackFirstAid)
            btnBack?.setOnClickListener { finish() }

            // Get custom guides container
            customGuidesContainer = findViewById<LinearLayout>(R.id.customGuidesContainer)

            // Load custom guides
            loadCustomGuides()

            // Add more guides button
            findViewById<Button>(R.id.btnAddGuide)?.setOnClickListener {
                showAddGuideDialog()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error loading guide", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showAddGuideDialog() {
        try {
            val dialogView = try {
                LayoutInflater.from(this).inflate(R.layout.dialog_add_guide, null)
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this, "Error loading form", Toast.LENGTH_SHORT).show()
                return
            }
            val etTitle = dialogView?.findViewById<EditText>(R.id.etGuideTitle)
            val etDescription = dialogView?.findViewById<EditText>(R.id.etGuideDescription)

            val dialog = AlertDialog.Builder(this)
                .setTitle("Add New First Aid Guide")
                .setView(dialogView)
                .setPositiveButton("Add") { _, _ ->
                    try {
                        val title = etTitle?.text?.toString()?.trim() ?: ""
                        val description = etDescription?.text?.toString()?.trim() ?: ""
                        if (title.isNotEmpty() && description.isNotEmpty()) {
                            addCustomGuide(title, description)
                            Toast.makeText(this, "First aid guide added", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this, "Please fill in both title and description", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        Toast.makeText(this, "Error adding guide", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Cancel", null)
                .create()

            dialog.show()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error showing dialog", Toast.LENGTH_SHORT).show()
        }
    }

    private fun addCustomGuide(title: String, description: String) {
        try {
            customGuidesContainer?.let { container ->
                // Create guide layout
                val guideLayout = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = getDrawable(R.drawable.rounded_box)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        setMargins(0, 0, 0, 16)
                    }
                    setPadding(16, 16, 16, 16)
                }

                // Add title
                val titleView = TextView(this).apply {
                    text = title
                    textSize = 18f
                    setTypeface(null, android.graphics.Typeface.BOLD)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        bottomMargin = 8
                    }
                }

                // Add description
                val descriptionView = TextView(this).apply {
                    text = description
                    textSize = 15f
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                }

                guideLayout.addView(titleView)
                guideLayout.addView(descriptionView)
                container.addView(guideLayout)

                // Save to SharedPreferences
                val guides = getCustomGuides().toMutableList()
                guides.add(Pair(title, description))
                saveCustomGuides(guides)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error adding guide", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadCustomGuides() {
        try {
            val guides = getCustomGuides()
            customGuidesContainer?.let { container ->
                guides.forEach { (title, description) ->
                    try {
                        val guideLayout = LinearLayout(this).apply {
                            orientation = LinearLayout.VERTICAL
                            background = getDrawable(R.drawable.rounded_box)
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            ).apply {
                                setMargins(0, 0, 0, 16)
                            }
                            setPadding(16, 16, 16, 16)
                        }

                        val titleView = TextView(this).apply {
                            text = title
                            textSize = 18f
                            setTypeface(null, android.graphics.Typeface.BOLD)
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            ).apply {
                                bottomMargin = 8
                            }
                        }

                        val descriptionView = TextView(this).apply {
                            text = description
                            textSize = 15f
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            )
                        }

                        guideLayout.addView(titleView)
                        guideLayout.addView(descriptionView)
                        container.addView(guideLayout)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getCustomGuides(): List<Pair<String, String>> {
        val guidesString = sharedPreferences.getString("custom_guides", "")
        return if (guidesString.isNullOrEmpty()) {
            emptyList()
        } else {
            guidesString.split("||").map { guide ->
                val parts = guide.split("|")
                if (parts.size == 2) {
                    Pair(parts[0], parts[1])
                } else {
                    Pair("", "")
                }
            }.filter { it.first.isNotEmpty() }
        }
    }

    private fun saveCustomGuides(guides: List<Pair<String, String>>) {
        val guidesString = guides.joinToString("||") { "${it.first}|${it.second}" }
        sharedPreferences.edit()
            .putString("custom_guides", guidesString)
            .apply()
    }
}
