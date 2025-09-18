package devilstudio.com.farmerfriend

import android.os.Bundle
import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import android.util.Log
import android.widget.TextView
import android.widget.Button
import android.view.View
import org.json.JSONObject
import java.io.IOException
import java.io.InputStream
import java.nio.charset.Charset

class MainActivity : AppCompatActivity() {
    private lateinit var mClassifier: Classifier
    private lateinit var mBitmap: Bitmap

    lateinit var myDialog: Dialog

    private var pname:String?=""
    private var pSymptoms:String?=""
    private var pManage:String?=""

    private var NameV:TextView?=null
    private var SymptomsV: TextView? =null
    private var ManageV:TextView?=null

    private val mCameraRequestCode = 0
    private val mInputSize = 200 //224
    private val mModelPath = "model.tflite"
    private val mLabelPath = "labels.txt"

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        setContentView(R.layout.activity_main)
        mClassifier = Classifier(assets, mModelPath, mLabelPath, mInputSize)

        // Initialize dialog
        myDialog = Dialog(this)

        // Find views by ID
        val diseaseInfoButton = findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.disease_info)
        val cameraButton = findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.mCameraButton)
        val resultTextView = findViewById<TextView>(R.id.mResultTextView)
        val resultTextView2 = findViewById<TextView>(R.id.mResultTextView_2)
        val photoImageView = findViewById<android.widget.ImageView>(R.id.mPhotoImageView)

        diseaseInfoButton.setOnClickListener {
            Log.d("MainActivity", "Disease info button clicked")
            customDialog()
        }

        cameraButton.setOnClickListener {
            val callCameraIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            startActivityForResult(callCameraIntent, mCameraRequestCode)
        }
    }

    private fun customDialog() {
        Log.d("MainActivity", "customDialog called")
        
        myDialog.setContentView(R.layout.detail_dailog_act)
        myDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        myDialog.show()
        Log.d("MainActivity", "Dialog shown")

        NameV = myDialog.findViewById(R.id.pltd_name)
        SymptomsV = myDialog.findViewById(R.id.symptoms)
        ManageV = myDialog.findViewById(R.id.management)
        val closeButton = myDialog.findViewById<Button>(R.id.closeButton)

        val resultTextView = findViewById<TextView>(R.id.mResultTextView)
        val diseaseName = resultTextView.text.toString()
        Log.d("MainActivity", "Disease name from result: $diseaseName")

        // Check if a disease has been detected
        if (diseaseName == "FarmerFriend" || diseaseName == "Plant Disease Detection" || diseaseName.contains("Tap camera")) {
            // No disease detected yet
            NameV!!.text = "No Disease Detected"
            SymptomsV!!.text = "Please take a photo of a plant leaf to detect diseases first."
            ManageV!!.text = "Use the camera button to capture an image of the plant you want to analyze."
        } else {
            // Disease has been detected, show information
            NameV!!.text = diseaseName

            try {
                val obj = JSONObject(loadJSONFromAsset())
                val jArray = obj.getJSONArray("plant_disease")
                var found = false
                
                for (i in 0 until jArray.length()) {
                    val plant = jArray.getJSONObject(i)
                    pname = plant.getString("name")

                    if (diseaseName.equals(pname)) {
                        pSymptoms = plant.getString("symptoms")
                        pManage = plant.getString("management")
                        found = true
                        break // Exit loop once we find the matching disease
                    }
                }
                
                // Set the text only after finding the matching disease
                if (found) {
                    SymptomsV!!.text = pSymptoms ?: "No symptoms data available"
                    ManageV!!.text = pManage ?: "No management data available"
                    Log.d("DiseaseInfo", "Found disease: $pname")
                    Log.d("DiseaseInfo", "Symptoms: $pSymptoms")
                    Log.d("DiseaseInfo", "Management: $pManage")
                } else {
                    SymptomsV!!.text = "Disease not found in database"
                    ManageV!!.text = "Please check the disease name or try taking another photo"
                    Log.d("DiseaseInfo", "Disease not found: $diseaseName")
                }
            } catch (e: IOException) {
                e.printStackTrace()
                SymptomsV!!.text = "Error loading disease data"
                ManageV!!.text = "Please try again"
            }
        }

        closeButton.setOnClickListener {
            myDialog.dismiss()
        }
    }



    private fun loadJSONFromAsset(): String? {
        var json: String? = null
        try {
            var inputStream: InputStream = this.assets.open("data.json")
            val size=inputStream.available()
            val buffer=ByteArray(size)
            val charset:Charset=Charsets.UTF_8
            inputStream.read(buffer)
            inputStream.close()
            json=String(buffer,charset)
        }
        catch (e:IOException){
            e.printStackTrace()
            return null
        }
        return json
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if(requestCode == mCameraRequestCode){
            if(resultCode == Activity.RESULT_OK && data != null) {
                mBitmap = data.extras!!.get("data") as Bitmap
                mBitmap = scaleImage(mBitmap)
                
                val photoImageView = findViewById<android.widget.ImageView>(R.id.mPhotoImageView)
                val resultTextView = findViewById<TextView>(R.id.mResultTextView)
                val resultTextView2 = findViewById<TextView>(R.id.mResultTextView_2)
                
                photoImageView.setImageBitmap(mBitmap)
                val model_output = mClassifier.recognizeImage(scaleImage(mBitmap)).firstOrNull()
                resultTextView.text = model_output?.title ?: "No disease detected"
                resultTextView2.text = "Confidence: ${String.format("%.2f", model_output?.confidence ?: 0.0f)}"
            }
        }
    }

    fun scaleImage(bitmap: Bitmap?): Bitmap {
        val width = bitmap!!.width
        val height = bitmap.height
        val scaledWidth = mInputSize.toFloat() / width
        val scaledHeight = mInputSize.toFloat() / height
        val matrix = Matrix()
        matrix.postScale(scaledWidth, scaledHeight)
        return Bitmap.createBitmap(bitmap, 0, 0, width, height, matrix, true)
    }
}

