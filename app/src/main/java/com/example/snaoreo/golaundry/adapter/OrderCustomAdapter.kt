package com.example.snaoreo.golaundry.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import com.example.snaoreo.R
import com.example.snaoreo.golaundry.model.OrderStatusModel

class OrderCustomAdapter(
    private val context: Context,
    private val orderList: List<OrderStatusModel>
) : BaseAdapter() {

    override fun getCount(): Int = orderList.size

    override fun getItem(position: Int): Any = orderList[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_order_custom, parent, false)

        val item = orderList[position]
        view.findViewById<TextView>(R.id.tvInvoiceId).text = item.invoiceId
        view.findViewById<TextView>(R.id.tvServiceName).text = item.serviceName
        view.findViewById<TextView>(R.id.tvEstimasi).text = item.estimasi
        view.findViewById<TextView>(R.id.tvOrderStatus).text = item.status

        return view
    }
}