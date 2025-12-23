package com.example.awaiquickresponse.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.awaiquickresponse.R
import com.example.awaiquickresponse.databinding.FragmentAboutBinding
import com.example.awaiquickresponse.viewmodel.AboutViewModel

/**
 * Fragment that displays information about the AWAI organization and the app design team,
 * based on the AWAI-Overview PDF document.
 */
class AboutFragment : Fragment() {

    private var _binding: FragmentAboutBinding? = null
    // This property is only valid between onCreateView and onDestroyView.
    private val binding get() = _binding!!

    // Using the recommended viewModels() KTX delegate for ViewModel creation.
    private val aboutViewModel: AboutViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAboutBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Load the AWAI organization information (in English only, based on current state)
        updateLanguageToEnglish()

        // Any link click listeners would be set up here if external links were implemented.
    }

    /**
     * Updates the text views with the English language strings, incorporating the Whakatauki,
     * Full Mission, and Objectives from the AWAI-Overview PDF.
     */
    private fun updateLanguageToEnglish() {
        // Define string resources for English only
        val headingRes = R.string.about_app_description_heading_english
        val whakataukiRes = R.string.about_whakatauki_english
        val visionRes = R.string.about_vision_english
        val missionFullRes = R.string.about_mission_full_english
        val objectivesRes = R.string.about_objectives_english
        val teamHeadingRes = R.string.about_team_heading_english

        // --- Main Content Update (Heading, Whakatauki, Vision, Full Mission, Objectives) ---
        binding.textAppHeading.text = getString(headingRes)
        binding.textWhakatauki.text = getString(whakataukiRes) // New Whakatauki field
        binding.textVision.text = getString(visionRes)
        binding.textMissionFull.text = getString(missionFullRes) // New Full Mission field
        binding.textObjectives.text = getString(objectivesRes) // New Objectives field

        // Ensure the team heading is updated
        binding.textTeamHeading.text = getString(teamHeadingRes)

        // --- Team Role Update (English only) ---
        val roleAumRes = R.string.team_role_aum_english
        val roleAngusRes = R.string.team_role_angus_english
        val roleKoellRes = R.string.team_role_koell_english
        val roleKootiRes = R.string.team_role_kooti_english
        val roleHamishRes = R.string.team_role_hamish_english

        binding.textRoleAum.text = getString(roleAumRes)
        binding.textRoleAngus.text = getString(roleAngusRes)
        binding.textRoleKoell.text = getString(roleKoellRes)
        binding.textRoleKooti.text = getString(roleKootiRes)
        binding.textRoleHamish.text = getString(roleHamishRes)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Ensure memory safety by clearing the binding reference
        _binding = null
    }
}