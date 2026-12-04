$word = New-Object -ComObject Word.Application
$word.Visible = $false
try {
    $docPath = "c:\D\ROBERT\Facultate\An 2\S1\P3\Application_Design_Virtual_Wardrobe.docx"
    $pdfPath = "c:\D\ROBERT\Facultate\An 2\S1\P3\Application_Design_Virtual_Wardrobe.pdf"
    $studentPdfPath = "c:\D\ROBERT\Facultate\An 2\S1\P3\RADOI_DANIEL-ROBERT.pdf"
    
    $doc = $word.Documents.Open($docPath)
    
    # 17 = wdFormatPDF
    $doc.SaveAs([ref]$pdfPath, [ref]17)
    $doc.SaveAs([ref]$studentPdfPath, [ref]17)
    
    $pages = $doc.ComputeStatistics(2)
    Write-Output "PAGE_COUNT: $pages"
    
    $doc.Close([ref]0)
} finally {
    $word.Quit()
}
