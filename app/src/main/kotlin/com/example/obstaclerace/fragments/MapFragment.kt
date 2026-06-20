package com.example.obstaclerace.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.obstaclerace.R
import com.example.obstaclerace.logic.ImageLoader

class MapFragment : Fragment() {
    private lateinit var mapImageView: ImageView
    private lateinit var mapLabel: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_map, container, false)
        mapImageView = view.findViewById(R.id.mapImageView)
        mapLabel = view.findViewById(R.id.mapLabel)
        return view
    }

    fun updateLocation(lat: Double, lng: Double) {
        mapLabel.text = "Location: $lat, $lng"
        // Using Glide (ImageLoader DP) to load a static map placeholder or external map image
        val staticMapUrl = "https://static-maps.yandex.ru/1.x/?ll=$lng,$lat&size=450,450&z=13&l=map&pt=$lng,$lat,pm2rdm"
        ImageLoader.getInstance(requireContext()).load(staticMapUrl, mapImageView)
    }
}
