package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.PaymentMethod
import com.example.model.VERIFIED_BADGE_FEE_BDT
import com.example.model.VIBNESS_SEND_MONEY_NUMBER
import com.example.model.VerificationDraft
import com.example.model.VerificationPaymentInfo
import com.example.ui.theme.AuroraCyan
import com.example.ui.theme.BkashMagenta
import com.example.ui.theme.BkashMagentaDark
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IceBlueTint
import com.example.ui.theme.NagadOrange
import com.example.ui.theme.NagadOrangeDark
import com.example.ui.theme.OceanCobalt
import com.example.ui.theme.RocketPurple
import com.example.ui.theme.RocketPurpleDark
import com.example.ui.theme.RoseError
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCard
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.UpayBlue
import com.example.ui.theme.UpayBlueDark
import com.example.ui.theme.VerifiedBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerificationPaymentModal(
    draft: VerificationDraft,
    onDismiss: () -> Unit,
    onSelectPaymentMethod: (PaymentMethod) -> Unit,
    onBackToPicker: () -> Unit,
    onSubmitPayment: (senderPhone: String, transactionId: String) -> Unit,
    onCopiedNumber: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    BackHandler {
        when {
            draft.submittedInfo != null -> onDismiss()
            draft.selectedMethod != null -> onBackToPicker()
            else -> onDismiss()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SlateSurface,
        contentColor = TextPrimary
    ) {
        when {
            draft.submittedInfo != null -> {
                VerificationReceiptContent(
                    info = draft.submittedInfo,
                    onDone = onDismiss
                )
            }
            draft.selectedMethod != null -> {
                VerificationSendMoneyContent(
                    feeBdt = draft.feeBdt,
                    method = draft.selectedMethod,
                    onBack = onBackToPicker,
                    onCopiedNumber = onCopiedNumber,
                    onSubmitPayment = onSubmitPayment
                )
            }
            else -> {
                VerificationPlanContent(
                    feeBdt = draft.feeBdt,
                    onDismiss = onDismiss,
                    onSelectPaymentMethod = onSelectPaymentMethod
                )
            }
        }
    }
}

@Composable
private fun VerificationPlanContent(
    feeBdt: Int,
    onDismiss: () -> Unit,
    onSelectPaymentMethod: (PaymentMethod) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
            .testTag("verification_plan_modal"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(VerifiedBlue.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Verified, contentDescription = null, tint = VerifiedBlue)
                }
                Column {
                    Text(
                        text = "Get Verified Badge",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "Official Vibness Creator Verification",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Filled.Close, contentDescription = "Close", tint = TextSecondary)
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SlateElevated,
            border = BorderStroke(1.dp, VerifiedBlue.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lifetime Creator Verification",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "৳$feeBdt BDT",
                        style = MaterialTheme.typography.titleLarge,
                        color = AuroraCyan,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "• Official blue checkmark next to your name on Profile, Feed, Reels, Videos & Messages",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Text(
                    text = "• Activated after submitting your Send Money TrxID and sender phone number",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        Text(
            text = "Pay ৳$feeBdt via Send Money",
            style = MaterialTheme.typography.titleSmall,
            color = OceanCobalt
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                VerifyWalletButton(
                    method = PaymentMethod.BKASH,
                    containerColor = BkashMagenta,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("verify_pay_bkash"),
                    onClick = { onSelectPaymentMethod(PaymentMethod.BKASH) }
                )
                VerifyWalletButton(
                    method = PaymentMethod.NAGAD,
                    containerColor = NagadOrange,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("verify_pay_nagad"),
                    onClick = { onSelectPaymentMethod(PaymentMethod.NAGAD) }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                VerifyWalletButton(
                    method = PaymentMethod.ROCKET,
                    containerColor = RocketPurple,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("verify_pay_rocket"),
                    onClick = { onSelectPaymentMethod(PaymentMethod.ROCKET) }
                )
                VerifyWalletButton(
                    method = PaymentMethod.UPAY,
                    containerColor = UpayBlue,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("verify_pay_upay"),
                    onClick = { onSelectPaymentMethod(PaymentMethod.UPAY) }
                )
            }
        }
    }
}

@Composable
private fun VerifyWalletButton(
    method: PaymentMethod,
    containerColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = Color.White
        ),
        modifier = modifier.height(54.dp)
    ) {
        Icon(Icons.Filled.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = method.displayName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun VerificationSendMoneyContent(
    feeBdt: Int,
    method: PaymentMethod,
    onBack: () -> Unit,
    onCopiedNumber: () -> Unit,
    onSubmitPayment: (senderPhone: String, transactionId: String) -> Unit
) {
    val clipboardManager = LocalClipboardManager.current
    val (brandColor, brandDark) = when (method) {
        PaymentMethod.BKASH -> BkashMagenta to BkashMagentaDark
        PaymentMethod.NAGAD -> NagadOrange to NagadOrangeDark
        PaymentMethod.ROCKET -> RocketPurple to RocketPurpleDark
        PaymentMethod.UPAY -> UpayBlue to UpayBlueDark
    }

    var senderPhone by remember { mutableStateOf("") }
    var transactionId by remember { mutableStateOf("") }
    val digitsOnlyPhone = senderPhone.filter { it.isDigit() }
    val isPhoneValid = digitsOnlyPhone.length in 10..13
    val isTrxValid = transactionId.trim().length >= 4

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
            .testTag("verification_send_money_modal"),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.linearGradient(listOf(brandColor, brandDark)))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "${method.displayName} Verification",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Send Money • Verified Badge",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.22f)
                ) {
                    Text(
                        text = "৳$feeBdt BDT",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SlateCard,
            border = BorderStroke(1.2.dp, brandColor.copy(alpha = 0.65f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Send Money Instructions",
                    style = MaterialTheme.typography.titleSmall,
                    color = AuroraCyan,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Payable Fee", color = TextMuted, style = MaterialTheme.typography.bodyMedium)
                    Text("৳$VERIFIED_BADGE_FEE_BDT BDT", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                }
                HorizontalDivider(color = SlateBorder)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Personal Number", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        Text(
                            text = VIBNESS_SEND_MONEY_NUMBER,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(VIBNESS_SEND_MONEY_NUMBER))
                            onCopiedNumber()
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, brandColor)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = "Copy Number",
                            tint = brandColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy Number", color = TextPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        OutlinedTextField(
            value = senderPhone,
            onValueChange = { if (it.length <= 13) senderPhone = it },
            label = { Text("Sender Phone Number") },
            placeholder = { Text("01XXXXXXXXX", color = TextMuted) },
            leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = brandColor) },
            supportingText = {
                if (senderPhone.isNotEmpty() && !isPhoneValid) {
                    Text("Enter a valid phone number (e.g. 017XXXXXXXX)", color = RoseError)
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = brandColor,
                unfocusedBorderColor = SlateBorder,
                focusedContainerColor = SlateCard,
                unfocusedContainerColor = SlateCard,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("verify_sender_phone_input")
        )

        OutlinedTextField(
            value = transactionId,
            onValueChange = { transactionId = it },
            label = { Text("Transaction ID (TrxID)") },
            placeholder = { Text("e.g. BKH92X10PL", color = TextMuted) },
            leadingIcon = { Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = brandColor) },
            supportingText = {
                if (transactionId.isNotEmpty() && !isTrxValid) {
                    Text("Enter at least 4 characters from your SMS TrxID", color = RoseError)
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = brandColor,
                unfocusedBorderColor = SlateBorder,
                focusedContainerColor = SlateCard,
                unfocusedContainerColor = SlateCard,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("verify_trx_id_input")
        )

        Button(
            onClick = { onSubmitPayment(digitsOnlyPhone, transactionId) },
            enabled = isPhoneValid && isTrxValid,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = brandColor,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("verify_submit_payment_button")
        ) {
            Text(
                text = "Submit & Unlock Verified Badge",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun VerificationReceiptContent(
    info: VerificationPaymentInfo,
    onDone: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp)
            .testTag("verification_receipt_modal"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(EmeraldSuccess.copy(alpha = 0.18f))
                .border(1.5.dp, EmeraldSuccess, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = "Verified",
                tint = EmeraldSuccess,
                modifier = Modifier.size(38.dp)
            )
        }

        Text(
            text = info.statusLabel,
            style = MaterialTheme.typography.titleLarge,
            color = EmeraldSuccess,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Your verification payment has been saved and your blue Verified Badge is now live on your profile.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = SlateCard,
            border = BorderStroke(1.dp, SlateBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReceiptRow("Method", "${info.paymentMethod.displayName} (Send Money)")
                ReceiptRow("Sent To", info.receiverNumber)
                ReceiptRow("Sender Phone", info.senderPhoneNumber)
                ReceiptRow("TrxID", info.transactionId)
                ReceiptRow("Fee Paid", "৳${info.feeBdt} BDT")
            }
        }

        OutlinedButton(
            onClick = onDone,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, AuroraCyan),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("verification_done_button")
        ) {
            Text(
                text = "Done",
                style = MaterialTheme.typography.titleSmall,
                color = OceanCobalt,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ReceiptRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold
        )
    }
}
