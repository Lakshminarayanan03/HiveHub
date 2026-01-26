package com.example.hivehub.organizer

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.hivehub.api.RetrofitClient
import com.example.hivehub.databinding.ActivityCreateEventBinding
import com.example.hivehub.models.CreateEventRequest
import com.example.hivehub.models.CreateEventResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*

class CreateEventActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateEventBinding
    private lateinit var sharedPreferences: SharedPreferences
    private val calendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            android.util.Log.d("CreateEvent", "onCreate: Layout inflation starting")
            binding = ActivityCreateEventBinding.inflate(layoutInflater)
            setContentView(binding.root)
            android.util.Log.d("CreateEvent", "onCreate: Layout inflation successful")
        } catch (e: Exception) {
            android.util.Log.e("CreateEvent", "onCreate: Layout inflation failed: ${e.message}")
            e.printStackTrace()
            return
        }

        sharedPreferences = getSharedPreferences("HiveHubPrefs", MODE_PRIVATE)

        setupToolbar()
        setupDateTimePickers()
        setupDropdowns()
        setupSubmitButton()
        android.util.Log.d("CreateEvent", "onCreate: Initialization complete")
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupDateTimePickers() {
        binding.etDate.setOnClickListener {
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    calendar.set(Calendar.YEAR, year)
                    calendar.set(Calendar.MONTH, month)
                    calendar.set(Calendar.DAY_OF_MONTH, day)
                    updateDateLabel()
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        binding.etTime.setOnClickListener {
            TimePickerDialog(
                this,
                { _, hour, minute ->
                    calendar.set(Calendar.HOUR_OF_DAY, hour)
                    calendar.set(Calendar.MINUTE, minute)
                    updateTimeLabel()
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                false
            ).show()
        }
    }

    private fun updateDateLabel() {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        binding.etDate.setText(format.format(calendar.time))
    }

    private fun updateTimeLabel() {
        val format = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        binding.etTime.setText(format.format(calendar.time))
    }

    private fun setupDropdowns() {
        val categories = arrayOf("Technical", "Cultural", "Sports", "General")
        val categoryAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, categories)
        binding.spinnerCategory.setAdapter(categoryAdapter)

        val eventTypes = arrayOf("Fest", "Workshop", "Seminar", "Competition", "Cultural", "Technical", "Sports")
        val typeAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, eventTypes)
        binding.spinnerEventType.setAdapter(typeAdapter)
    }

    private fun setupSubmitButton() {
        binding.btnSubmit.setOnClickListener {
            if (validateForm()) {
                submitEvent()
            }
        }
    }

    private fun validateForm(): Boolean {
        if (binding.etTitle.text.isNullOrBlank()) {
            binding.etTitle.error = "Title required"
            return false
        }
        if (binding.etDescription.text.isNullOrBlank()) {
            binding.etDescription.error = "Description required"
            return false
        }
        if (binding.etVenue.text.isNullOrBlank()) {
            binding.etVenue.error = "Venue required"
            return false
        }
        if (binding.etDate.text.isNullOrBlank()) {
            Toast.makeText(this, "Please select a date", Toast.LENGTH_SHORT).show()
            return false
        }
        if (binding.etTime.text.isNullOrBlank()) {
            Toast.makeText(this, "Please select a time", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun submitEvent() {
        val token = com.example.hivehub.utils.SecurityUtils.getToken(this)
        
        if (token == null) {
            android.util.Log.e("CreateEvent", "No auth token found, cannot submit")
            Toast.makeText(this, "Session expired, please login again", Toast.LENGTH_SHORT).show()
            return
        }
        
        val eventDateTime = "${binding.etDate.text} ${binding.etTime.text}"
        
        val request = CreateEventRequest(
            title = binding.etTitle.text.toString(),
            description = binding.etDescription.text.toString(),
            eventDate = eventDateTime,
            venue = binding.etVenue.text.toString(),
            fee = binding.etFee.text.toString().toDoubleOrNull() ?: 0.0,
            category = binding.spinnerCategory.text.toString().lowercase(),
            eventType = binding.spinnerEventType.text.toString().lowercase(),
            maxParticipants = binding.etMaxParticipants.text.toString().toIntOrNull()
        )

        binding.btnSubmit.isEnabled = false
        binding.btnSubmit.text = "Creating..."

        RetrofitClient.instance.createEvent("Bearer $token", request).enqueue(object : Callback<CreateEventResponse> {
            override fun onResponse(call: Call<CreateEventResponse>, response: Response<CreateEventResponse>) {
                binding.btnSubmit.isEnabled = true
                binding.btnSubmit.text = "Create Event"

                if (response.isSuccessful && response.body()?.success == true) {
                    Toast.makeText(this@CreateEventActivity, "Event sent for approval!", Toast.LENGTH_LONG).show()
                    finish()
                } else {
                    val errorMsg = response.body()?.message ?: "Failed to create event"
                    Toast.makeText(this@CreateEventActivity, errorMsg, Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<CreateEventResponse>, t: Throwable) {
                binding.btnSubmit.isEnabled = true
                binding.btnSubmit.text = "Create Event"
                Toast.makeText(this@CreateEventActivity, "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}
