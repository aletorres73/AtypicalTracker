package com.example.atypicaltracker.domain.model.mappers.ordermappers

import com.example.atypicaltracker.domain.model.local.OrderDetailModel
import com.example.atypicaltracker.domain.model.local.OrderModel
import com.example.atypicaltracker.domain.model.remote.OrderDetailRemoteResult
import com.example.atypicaltracker.domain.model.remote.OrderRemoteResult

fun OrderDetailModel.toOrderDetailRemoteResult() = OrderDetailRemoteResult(
    id = id,
    article = article,
    quantity = quantity,
    modules = modules,
    color = color,
)

fun OrderDetailRemoteResult.toOrderDetailModel() = OrderDetailModel(
    id = id,
    article = article,
    modules = modules,
    quantity = quantity,
    color = color,
)

fun OrderModel.toOrderRemoteResult() = OrderRemoteResult(
    id = id,
    clientId = clientId,
    clientName = clientName,
    comments = comments,
    deliveryTime = deliveryTime,
    date = date,
    orderDetail = orderDetail.map { it.toOrderDetailRemoteResult() }.toMutableList(),
    isComplete = isComplete,
    inProgress = inProgress,
    isFinished = isFinished,
    isPending = isPending,
    userId = userId,
    userName = userName
)

fun OrderRemoteResult.toOrderModel() = OrderModel(
    id = id,
    clientId = clientId,
    clientName = clientName,
    comments = comments,
    deliveryTime = deliveryTime,
    date = date,
    orderDetail = orderDetail.map { it.toOrderDetailModel() }.toMutableList(),
    isComplete = isComplete,
    inProgress = inProgress,
    isFinished = isFinished,
    isPending = isPending,
    userId = userId,
    userName = userName
)
