package com.example.aranatomyviewer

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.ar.core.HitResult
import com.google.ar.core.Plane
import com.google.ar.sceneform.AnchorNode
import com.google.ar.sceneform.rendering.ModelRenderable
import com.google.ar.sceneform.ux.ArFragment
import com.google.ar.sceneform.ux.TransformableNode

class MainActivity : AppCompatActivity() {
    private lateinit var arFragment: ArFragment
    private var modelRenderable: ModelRenderable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        arFragment = supportFragmentManager.findFragmentById(R.id.arFragment) as ArFragment

        loadModel()

        arFragment.setOnTapArPlaneListener { hitResult: HitResult, plane: Plane, _ ->
            if (modelRenderable == null) return@setOnTapArPlaneListener

            val anchor = hitResult.createAnchor()
            val anchorNode = AnchorNode(anchor)
            anchorNode.setParent(arFragment.arSceneView.scene)

            val model = TransformableNode(arFragment.transformationSystem)
            model.setParent(anchorNode)
            model.renderable = modelRenderable
            model.select()

            Toast.makeText(this, "Tap a body part to learn more!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadModel() {
        ModelRenderable.builder()
            .setSource(this, Uri.parse("anatomy_model.sfb"))
            .build()
            .thenAccept { modelRenderable = it }
            .exceptionally {
                Toast.makeText(this, "Unable to load model", Toast.LENGTH_SHORT).show()
                null
            }
    }
}