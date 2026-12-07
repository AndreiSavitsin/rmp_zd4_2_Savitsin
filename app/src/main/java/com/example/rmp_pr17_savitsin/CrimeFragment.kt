package com.example.rmp_pr17_savitsin

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.text.Editable
import android.text.TextWatcher
import android.text.format.DateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import kotlin.concurrent.thread

private const val REQUEST_CONTACT = 1
private const val DATE_FORMAT = "EEE, MMM, dd"
private const val REQUEST_CONTACTS_PERMISSION_PICK = 100
private const val REQUEST_CONTACTS_PERMISSION_CALL = 101

class CrimeFragment : Fragment() {

    private lateinit var crime: Crime
    private lateinit var titleField: EditText
    private lateinit var senderField: EditText
    private lateinit var dateButton: Button
    private lateinit var reportButton: Button
    private lateinit var suspectButton: Button
    private lateinit var callSuspectButton: Button
    private lateinit var solvedCheckBox: CheckBox
    private lateinit var typeSpinner: Spinner

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_crime, container, false)

        titleField = view.findViewById(R.id.crime_title)
        senderField = view.findViewById(R.id.crime_sender)
        dateButton = view.findViewById(R.id.crime_date)
        reportButton = view.findViewById(R.id.send_crime_report)
        suspectButton = view.findViewById(R.id.choose_suspect)
        callSuspectButton = view.findViewById(R.id.call_suspect_btn)
        solvedCheckBox = view.findViewById(R.id.status)
        typeSpinner = view.findViewById(R.id.type_spinner)

        val adapter = ArrayAdapter.createFromResource(
            requireContext(),
            R.array.crime_types,
            android.R.layout.simple_spinner_item
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        typeSpinner.adapter = adapter

        val crimeId = arguments?.getString(ARG_CRIME_ID) ?: ""

        thread {
            crime = CrimeRepository.get().getCrime(crimeId) ?: Crime()
            requireActivity().runOnUiThread {
                titleField.setText(crime.title)
                senderField.setText(crime.sender)
                solvedCheckBox.isChecked = crime.isSolved
                dateButton.text = DateFormat.format(DATE_FORMAT, crime.date).toString()

                val typePosition = if (crime.type == "Административное") 1 else 0
                typeSpinner.setSelection(typePosition)

                updateUI()
            }
        }

        view.findViewById<Button>(R.id.btn_back).setOnClickListener {
            saveCrime()
            requireActivity().supportFragmentManager.popBackStack()
        }

        return view
    }

    private fun saveCrime() {
        crime.type = typeSpinner.selectedItem.toString()
        crime.title = titleField.text.toString()
        crime.sender = senderField.text.toString()
        crime.isSolved = solvedCheckBox.isChecked
        thread {
            CrimeRepository.get().updateCrime(crime)
        }
    }

    override fun onPause() {
        super.onPause()
        saveCrime()
    }

    override fun onStart() {
        super.onStart()

        fun checkButton() {
            val isTitleEmpty = titleField.text.toString().isEmpty()
            val isSolved = solvedCheckBox.isChecked
            dateButton.isEnabled = isSolved && !isTitleEmpty
        }

        val titleWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                crime.title = s.toString()
            }
            override fun afterTextChanged(s: Editable?) {}
        }
        titleField.addTextChangedListener(titleWatcher)

        val senderWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                crime.sender = s.toString()
            }
            override fun afterTextChanged(s: Editable?) {}
        }
        senderField.addTextChangedListener(senderWatcher)

        solvedCheckBox.setOnCheckedChangeListener { _, isChecked ->
            crime.isSolved = isChecked
            checkButton()
        }

        typeSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                crime.type = parent?.getItemAtPosition(position).toString()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        checkButton()

        dateButton.setOnClickListener {
            val message: String = when {
                titleField.text.toString().isNotEmpty() && solvedCheckBox.isChecked ->
                    "данные готовы к отправке!"
                titleField.text.toString().isNotEmpty() ->
                    "Укажите, что преступление раскрыто!"
                solvedCheckBox.isChecked ->
                    "Укажите название преступления!"
                else ->
                    "Укажите, что преступление раскрыто и его название!"
            }
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }

        reportButton.setOnClickListener {
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, getCrimeReport())
                putExtra(Intent.EXTRA_SUBJECT, getString(R.string.criminalIntent))
            }.also { intent ->
                val chooserIntent = Intent.createChooser(
                    intent,
                    getString(R.string.sendCrime)
                )
                startActivity(chooserIntent)
            }
        }

        suspectButton.setOnClickListener {
            val permission = android.Manifest.permission.READ_CONTACTS
            if (ContextCompat.checkSelfPermission(
                    requireContext(), permission
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                openContactPicker()
            } else {
                requestPermissions(arrayOf(permission), REQUEST_CONTACTS_PERMISSION_PICK)
            }
        }

        callSuspectButton.setOnClickListener {
            if (crime.suspectPhoneId.isBlank()) {
                Toast.makeText(context, getString(R.string.crime_call_no_number), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val permission = android.Manifest.permission.READ_CONTACTS
            if (ContextCompat.checkSelfPermission(
                    requireContext(), permission
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                dialSuspect(crime.suspectPhoneId)
            } else {
                requestPermissions(arrayOf(permission), REQUEST_CONTACTS_PERMISSION_CALL)
            }
        }
    }

    private fun openContactPicker() {
        val pickContactIntent = Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI)
        val pm = requireActivity().packageManager
        val resolved = pm.resolveActivity(pickContactIntent, PackageManager.MATCH_DEFAULT_ONLY)
        if (resolved == null) {
            Toast.makeText(context, "На устройстве нет приложения «Контакты»", Toast.LENGTH_SHORT).show()
            return
        }
        startActivityForResult(pickContactIntent, REQUEST_CONTACT)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != Activity.RESULT_OK) return
        if (requestCode != REQUEST_CONTACT || data == null) return

        val contactUri = data.data ?: return
        val queryFields = arrayOf(ContactsContract.Contacts.DISPLAY_NAME, ContactsContract.Contacts._ID)
        val cursor = requireActivity().contentResolver.query(contactUri, queryFields, null, null, null)

        cursor?.use {
            if (it.count == 0) return
            it.moveToFirst()
            crime.suspect = it.getString(0)
            crime.suspectPhoneId = it.getString(1)

            thread {
                CrimeRepository.get().updateCrime(crime)
            }
            updateUI()
        }
    }

    private fun updateUI() {
        if (crime.suspect.isNotBlank()) {
            suspectButton.text = crime.suspect
        } else {
            suspectButton.text = getString(R.string.crime_suspect_text)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        val granted = grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED

        when (requestCode) {
            REQUEST_CONTACTS_PERMISSION_PICK -> {
                if (granted) {
                    openContactPicker()
                } else {
                    Toast.makeText(context, "Без разрешения на контакты выбрать подозреваемого нельзя", Toast.LENGTH_SHORT).show()
                }
            }
            REQUEST_CONTACTS_PERMISSION_CALL -> {
                if (granted) {
                    if (crime.suspectPhoneId.isNotBlank()) {
                        dialSuspect(crime.suspectPhoneId)
                    }
                } else {
                    Toast.makeText(context, getString(R.string.crime_call_no_permission), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun getCrimeReport(): String {
        val solvedString = if (crime.isSolved) getString(R.string.solved) else getString(R.string.notSolved)
        val dateString = DateFormat.format(DATE_FORMAT, crime.date).toString()
        val suspect = if (crime.suspect.isBlank()) getString(R.string.noSuspect) else getString(R.string.suspect, crime.suspect)
        val senderString = if (crime.sender.isBlank()) "не указан" else crime.sender
        return "Преступление: ${crime.title}\nДата: $dateString\nСтатус: $solvedString\nОтправитель: $senderString\nПодозреваемый: $suspect"
    }

    private fun dialSuspect(contactId: String) {
        val phoneQueryFields = arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER)
        val whereClause = "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?"
        val whereArgs = arrayOf(contactId)

        val phoneCursor = requireActivity().contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            phoneQueryFields, whereClause, whereArgs, null
        )

        phoneCursor?.use {
            if (it.count == 0) {
                Toast.makeText(context, getString(R.string.crime_call_no_number), Toast.LENGTH_SHORT).show()
                return
            }
            it.moveToFirst()
            val phoneNumber = it.getString(0)
            val phoneUri = Uri.parse("tel:$phoneNumber")
            val dialIntent = Intent(Intent.ACTION_DIAL, phoneUri)
            startActivity(dialIntent)
        }
    }

    companion object {
        private const val ARG_CRIME_ID = "crime_id"

        fun newInstance(crimeId: String): CrimeFragment {
            val fragment = CrimeFragment()
            val args = Bundle().apply { putString(ARG_CRIME_ID, crimeId) }
            fragment.arguments = args
            return fragment
        }
    }
}