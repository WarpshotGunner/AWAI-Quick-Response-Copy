package com.example.awaiquickresponse.ui

import androidx.recyclerview.widget.DiffUtil
import com.example.awaiquickresponse.domain.Contact

class DiffCallback : DiffUtil.ItemCallback<Contact>() {
    override fun areItemsTheSame(oldItem: Contact, newItem: Contact): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Contact, newItem: Contact): Boolean {
        return oldItem == newItem
    }
}