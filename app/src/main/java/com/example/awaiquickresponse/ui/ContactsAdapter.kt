package com.example.awaiquickresponse.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.awaiquickresponse.databinding.ItemContactBinding
import com.example.awaiquickresponse.domain.Contact
import com.example.awaiquickresponse.R

class ContactsAdapter (
    private var onContactClicked: (Contact) -> Unit
) : ListAdapter<Contact, ContactsAdapter.ContactViewHolder>(DiffCallback()) {
    inner class ContactViewHolder(private val binding: ItemContactBinding):
            RecyclerView.ViewHolder(binding.root) {
        fun bind (contact: Contact) {
            binding.apply {
                contactName.text = contact.firstName + " " + contact.lastName
                contactRelationship.text = contact.relationship
                if (contact.emergencyContact) {
                    statusIcon.setImageResource(R.drawable.ic_emergency_contact)
                }

                // Handle item click -> navigate to details/edit
                root.setOnClickListener {
                    onContactClicked(contact)
                }
            }
        }
            }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
        val binding = ItemContactBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ContactViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}