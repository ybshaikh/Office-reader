package com.example.data

object SampleDocuments {
    val samples = listOf(
        DocumentItem(
            id = "sample_word",
            name = "Project_Proposal.docx",
            uri = null,
            type = DocumentType.WORD,
            sizeBytes = 24500L,
            isSample = true,
            sampleContentText = """
                Project Proposal & Overview (प्रोजेक्ट प्रस्ताव)
                
                1. Introduction (परिचय):
                This document outlines the scope and implementation plan for our new Android Document Reader application. It supports reading Word, Excel, PowerPoint, and PDF files natively on Android.
                
                हा दस्तऐवज आमच्या नवीन अँड्रॉइड डॉक्युमेंट रीडर ॲप्लिकेशनच्या व्याप्तीची रूपरेषा देतो. हे वर्ड, एक्सेल, पॉवरपॉइंट आणि पीडीएफ फाइल्स वाचण्यास समर्थन देते.
                
                2. Key Features (प्रमुख वैशिष्ट्ये):
                - Fast and responsive document rendering.
                - Support for .docx, .xlsx, .pptx, and .pdf formats.
                - Built-in sample documents for instant testing.
                - Light and dark theme support with Marathi & English user interface.
                
                - जलद आणि प्रतिसाद देणारे दस्तऐवज रेकॉर्डिंग.
                - .docx, .xlsx, .pptx आणि .pdf फॉरमॅट्ससाठी समर्थन.
                - त्वरित चाचणीसाठी इन-बिल्ट नमुना दस्तऐवज.
                - मराठी आणि इंग्रजी यूजर इंटरफेससह लाइट आणि डार्क थीम समर्थन.
                
                3. Conclusion (निष्कर्ष):
                This application empowers users to seamlessly view office and PDF documents on the go.
            """.trimIndent()
        ),
        DocumentItem(
            id = "sample_excel",
            name = "Q3_Budget_Sheet.xlsx",
            uri = null,
            type = DocumentType.EXCEL,
            sizeBytes = 18200L,
            isSample = true,
            sampleContentText = """
                Financial Spreadsheet Summary (आर्थिक स्प्रेडशीट सारांश)
                
                Sheet 1: Q3 Budget & Expenses (तिमाही ३ बजेट आणि खर्च)
                
                Category (वर्ग) | Allocated (मंजूर) | Spent (खर्च) | Status (स्थिती)
                ------------------------------------------------------------
                Software Licenses | $5,000 | $4,800 | Approved (मान्यताप्राप्त)
                Cloud Hosting | $2,400 | $2,150 | On Track (प्रगतीपथावर)
                Marketing & Ads | $10,000 | $9,500 | Active (सक्रिय)
                Office Supplies | $1,200 | $980 | Saved (बचत)
                R&D Equipment | $15,000 | $14,200 | Completed (पूर्ण)
                
                Total Budget: $33,600
                Total Spent: $31,630
                Net Savings: $1,970
            """.trimIndent()
        ),
        DocumentItem(
            id = "sample_ppt",
            name = "Company_Presentation.pptx",
            uri = null,
            type = DocumentType.POWERPOINT,
            sizeBytes = 51200L,
            isSample = true,
            sampleContentText = """
                Presentation Slide Deck (प्रेझेंटेशन स्लाइड डेक)
                
                Slide 1: Welcome to DocReader Enterprise
                Empowering mobile productivity with lightning-fast document viewing.
                डॉक्युमेंट रीडर एंटरप्राइझमध्ये आपले स्वागत आहे.
                
                Slide 2: Supported Formats
                - Word (.docx) documents with rich text parsing.
                - Excel (.xlsx) spreadsheets with tabular data.
                - PowerPoint (.pptx) presentations with slide navigation.
                - PDF documents with native renderer support.
                
                Slide 3: User Experience & Performance
                Optimized memory usage, clean Material 3 design, and smooth scrolling across all form factors.
            """.trimIndent()
        ),
        DocumentItem(
            id = "sample_pdf",
            name = "User_Manual_v1.pdf",
            uri = null,
            type = DocumentType.PDF,
            sizeBytes = 89000L,
            isSample = true,
            sampleContentText = """
                Official User Manual (अधिकृत युजर मॅन्युअल)
                
                Chapter 1: Getting Started
                Welcome to DocReader. Tap the "Open File" button on the home dashboard to select any PDF, Word, Excel, or PowerPoint file from your device storage.
                
                प्रकरण १: सुरुवात करणे
                डॉक्युमेंट रीडरमध्ये आपले स्वागत आहे. तुमच्या डिव्हाइस स्टोरेजमधून कोणतीही पीडीएफ, वर्ड, एक्सेल किंवा पॉवरपॉइंट फाइल निवडण्यासाठी होम डॅशबोर्डवरील "फाइल उघडा" बटण टॅप करा.
                
                Chapter 2: Reading & Navigation
                Use the built-in search bar to find keywords within documents. Adjust font size using the top reader settings menu for comfortable reading.
                
                Chapter 3: Support & Feedback
                For any questions or feedback, reach out to support.
            """.trimIndent()
        )
    )
}
