package com.example.ceynest

import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class EmergencyChecklistActivity : AppCompatActivity() {
    private lateinit var sharedPreferences: SharedPreferences
    private var customChecklistContainer: LinearLayout? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            setContentView(R.layout.activity_emergency_checklist)

            sharedPreferences = getSharedPreferences("EmergencyChecklist", MODE_PRIVATE)

            val backButton = findViewById<ImageButton>(R.id.btnBackSafety)
            backButton?.setOnClickListener {
                finish() // ✅ return to EmergencyFragment
            }

            // Get custom checklist container
            customChecklistContainer = findViewById<LinearLayout>(R.id.customChecklistContainer)

            // Load saved checkbox states
            loadCheckboxStates()
            
            // Load custom checklists
            loadCustomChecklists()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error loading checklist", Toast.LENGTH_SHORT).show()
        }

        // Save buttons functionality (works offline using SharedPreferences)
        findViewById<Button>(R.id.btnSaveBeforeLeaving)?.setOnClickListener {
            saveAllCheckboxStates()
            Toast.makeText(this, "Checklist saved", Toast.LENGTH_SHORT).show()
        }
        
        findViewById<Button>(R.id.btnSaveHealth)?.setOnClickListener {
            saveAllCheckboxStates()
            Toast.makeText(this, "Checklist saved", Toast.LENGTH_SHORT).show()
        }
        
        findViewById<Button>(R.id.btnSaveDuringTravel)?.setOnClickListener {
            saveAllCheckboxStates()
            Toast.makeText(this, "Checklist saved", Toast.LENGTH_SHORT).show()
        }
        
        // Add more checklists button
        findViewById<Button>(R.id.btnAddChecklist)?.setOnClickListener {
            showAddChecklistDialog()
        }
    }
    
    private fun showAddChecklistDialog() {
        try {
            val dialogView = try {
                LayoutInflater.from(this).inflate(R.layout.dialog_add_checklist, null)
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this, "Error loading form", Toast.LENGTH_SHORT).show()
                return
            }
            val editText = dialogView?.findViewById<EditText>(R.id.etChecklistItem)
            
            val dialog = AlertDialog.Builder(this)
                .setTitle("Add New Checklist Item")
                .setView(dialogView)
                .setPositiveButton("Add") { _, _ ->
                    try {
                        val itemText = editText?.text?.toString()?.trim() ?: ""
                        if (itemText.isNotEmpty()) {
                            addCustomChecklistItem(itemText)
                            Toast.makeText(this, "Checklist item added", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this, "Please enter a checklist item", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        Toast.makeText(this, "Error adding item", Toast.LENGTH_SHORT).show()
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
    
    private fun addCustomChecklistItem(itemText: String) {
        try {
            // Create checkbox
            val checkBox = CheckBox(this).apply {
                text = itemText
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 8, 0, 8)
                }
            }
            
            // Add to container
            customChecklistContainer?.addView(checkBox)
            
            // Save to SharedPreferences
            val customItems = getCustomChecklistItems().toMutableList()
            customItems.add(itemText)
            saveCustomChecklistItems(customItems)
            
            // Save checkbox state
            val key = "checkbox_${itemText.hashCode()}"
            sharedPreferences.edit().putBoolean(key, false).apply()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error adding checklist item", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun loadCustomChecklists() {
        try {
            val customItems = getCustomChecklistItems()
            customChecklistContainer?.let { container ->
                customItems.forEach { itemText ->
                    try {
                        val checkBox = CheckBox(this).apply {
                            text = itemText
                            layoutParams = LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.MATCH_PARENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT
                            ).apply {
                                setMargins(0, 8, 0, 8)
                            }
                            // Load saved state
                            val key = "checkbox_${itemText.hashCode()}"
                            isChecked = sharedPreferences.getBoolean(key, false)
                        }
                        container.addView(checkBox)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    private fun getCustomChecklistItems(): List<String> {
        val itemsString = sharedPreferences.getString("custom_checklist_items", "")
        return if (itemsString.isNullOrEmpty()) {
            emptyList()
        } else {
            itemsString.split("|")
        }
    }
    
    private fun saveCustomChecklistItems(items: List<String>) {
        sharedPreferences.edit()
            .putString("custom_checklist_items", items.joinToString("|"))
            .apply()
    }

    private fun saveAllCheckboxStates() {
        try {
            val editor = sharedPreferences.edit()
            val rootView = window.decorView.rootView as? ViewGroup
            rootView?.let {
                saveCheckboxStatesRecursive(it, editor)
            }
            editor.apply()
        } catch (e: Exception) {
            // Silently handle any errors to prevent crashes
            e.printStackTrace()
        }
    }

    private fun saveCheckboxStatesRecursive(viewGroup: ViewGroup, editor: SharedPreferences.Editor) {
        try {
            for (i in 0 until viewGroup.childCount) {
                val child = viewGroup.getChildAt(i)
                if (child is CheckBox) {
                    // Use text as key since checkboxes don't have IDs
                    val text = child.text.toString()
                    if (text.isNotEmpty()) {
                        val key = "checkbox_${text.hashCode()}"
                        editor.putBoolean(key, child.isChecked)
                    }
                } else if (child is ViewGroup) {
                    saveCheckboxStatesRecursive(child, editor)
                }
            }
        } catch (e: Exception) {
            // Silently handle any errors
            e.printStackTrace()
        }
    }

    private fun loadCheckboxStates() {
        try {
            val rootView = window.decorView.rootView as? ViewGroup
            rootView?.let {
                loadCheckboxStatesRecursive(it)
            }
        } catch (e: Exception) {
            // Silently handle any errors to prevent crashes
            e.printStackTrace()
        }
    }

    private fun loadCheckboxStatesRecursive(viewGroup: ViewGroup) {
        try {
            for (i in 0 until viewGroup.childCount) {
                val child = viewGroup.getChildAt(i)
                if (child is CheckBox) {
                    val text = child.text.toString()
                    if (text.isNotEmpty()) {
                        val key = "checkbox_${text.hashCode()}"
                        child.isChecked = sharedPreferences.getBoolean(key, false)
                    }
                } else if (child is ViewGroup) {
                    loadCheckboxStatesRecursive(child)
                }
            }
        } catch (e: Exception) {
            // Silently handle any errors
            e.printStackTrace()
        }
    }
}
