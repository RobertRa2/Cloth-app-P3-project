$word = New-Object -ComObject Word.Application
$word.Visible = $false
try {
    $docPath = "c:\D\ROBERT\Facultate\An 2\S1\P3\Application_Design_Virtual_Wardrobe_Final.docx"
    $pdfPath = "c:\D\ROBERT\Facultate\An 2\S1\P3\Application_Design_Virtual_Wardrobe_Final.pdf"
    
    $doc = $word.Documents.Open($docPath)
    $doc.SaveAs([ref]$pdfPath, [ref]17)
    $pages = $doc.ComputeStatistics(2)
    Write-Output "FINAL_PDF_PAGE_COUNT: $pages"
    $doc.Close([ref]0)
} finally {
    $word.Quit()
}
